package com.cityroute.plan.explain;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

/**
 * Asks an LLM to phrase the solver's numbers. The prompt forbids inventing
 * times or scores. Any failure falls back to the template.
 */
@Component
@Primary
public class LlmItineraryExplainer implements ItineraryExplainer {

    private static final Logger log = LoggerFactory.getLogger(LlmItineraryExplainer.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Dublin"));

    private final RouteProperties properties;
    private final TemplateItineraryExplainer template;
    private final HttpClient http = HttpClient.newHttpClient();

    public LlmItineraryExplainer(RouteProperties properties, TemplateItineraryExplainer template) {
        this.properties = properties;
        this.template = template;
    }

    @Override
    public Explanation explain(ItineraryPlan plan) {
        Explanation fallback = template.explain(plan);
        String apiKey = properties.llm().apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return fallback;
        }
        try {
            String body = """
                    {"model":"%s","temperature":0,"messages":[{"role":"system","content":%s},{"role":"user","content":%s}]}
                    """.formatted(
                    properties.llm().model(),
                    json(systemPrompt()),
                    json(userPrompt(plan)));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.llm().baseUrl() + "/chat/completions"))
                    .timeout(properties.llm().timeout())
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("LLM explainer HTTP {}", response.statusCode());
                return fallback;
            }
            String content = extractContent(response.body());
            if (content == null || content.isBlank()) {
                return fallback;
            }
            return new Explanation(content, "LLM");
        } catch (Exception ex) {
            log.warn("LLM explainer failed, using template", ex);
            return fallback;
        }
    }

    private static String systemPrompt() {
        return "You write a short Dublin walking-day briefing. Use only the numbers in the user message. "
                + "Do not invent times, scores, walk minutes, or skip reasons. Two or three sentences. English.";
    }

    private static String userPrompt(ItineraryPlan plan) {
        String stops = plan.stops().stream()
                .map(stop -> formatStop(stop))
                .collect(Collectors.joining("; "));
        String skipped = plan.skipped().stream()
                .map(skip -> formatSkip(skip))
                .collect(Collectors.joining("; "));
        return "Score: " + plan.score()
                + ". Mode: " + plan.mode().name()
                + ". Walk minutes including return: " + plan.totalWalkMinutes()
                + ". Stops: " + (stops.isBlank() ? "none" : stops)
                + ". Skipped: " + (skipped.isBlank() ? "none" : skipped);
    }

    private static String formatStop(PlannedStop stop) {
        return stop.name() + " arrive " + TIME.format(stop.arriveAt())
                + " wait " + stop.waitMinutes() + " min leave " + TIME.format(stop.departAt())
                + " walk-in " + stop.walkMinutes() + " min";
    }

    private static String formatSkip(SkippedStop skip) {
        return skip.name() + " reason " + skip.reason() + " detail " + skip.detail();
    }

    public static String extractContent(String json) {
        String marker = "\"content\":";
        int at = json.indexOf(marker);
        if (at < 0) {
            return null;
        }
        int start = json.indexOf('"', at + marker.length());
        if (start < 0) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        boolean escape = false;
        for (int i = start + 1; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (escape) {
                out.append(ch == 'n' ? '\n' : ch);
                escape = false;
            } else if (ch == '\\') {
                escape = true;
            } else if (ch == '"') {
                return out.toString();
            } else {
                out.append(ch);
            }
        }
        return null;
    }

    private static String json(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
