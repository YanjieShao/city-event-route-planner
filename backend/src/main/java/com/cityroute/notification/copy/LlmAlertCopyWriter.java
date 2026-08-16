package com.cityroute.notification.copy;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.VisitedStop;
import com.cityroute.plan.explain.LlmItineraryExplainer;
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
import java.util.stream.Collectors;

/**
 * Phrases a disruption SMS from matcher numbers. Prompt forbids inventing
 * minutes or stop names. Falls back to the template when the key is blank.
 */
@Component
@Primary
public class LlmAlertCopyWriter implements AlertCopyWriter {

    private static final Logger log = LoggerFactory.getLogger(LlmAlertCopyWriter.class);

    private final RouteProperties properties;
    private final TemplateAlertCopyWriter template;
    private final HttpClient http = HttpClient.newHttpClient();

    public LlmAlertCopyWriter(RouteProperties properties, TemplateAlertCopyWriter template) {
        this.properties = properties;
        this.template = template;
    }

    @Override
    public AlertCopy write(String itineraryTitle, String destination, DisruptionImpact impact) {
        AlertCopy fallback = template.write(itineraryTitle, destination, impact);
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
                    json(userPrompt(itineraryTitle, destination, impact)));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.llm().baseUrl() + "/chat/completions"))
                    .timeout(properties.llm().timeout())
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return fallback;
            }
            String content = LlmItineraryExplainer.extractContent(response.body());
            if (content == null || content.isBlank()) {
                return fallback;
            }
            return new AlertCopy(impact.disruption().title(), content.trim(), "LLM");
        } catch (Exception ex) {
            log.warn("LLM alert copy failed, using template", ex);
            return fallback;
        }
    }

    private static String systemPrompt() {
        return "Write one short SMS about a Dublin walking-day disruption. "
                + "Use only the numbers and stop names in the user message. "
                + "Do not invent minutes, streets, or extra stops. English.";
    }

    private static String userPrompt(String itineraryTitle, String destination, DisruptionImpact impact) {
        String stops = impact.affectedStops().stream()
                .map(VisitedStop::name)
                .collect(Collectors.joining(", "));
        return "Title: " + impact.disruption().title()
                + ". Extra walk minutes: " + impact.extraWalkMinutes()
                + ". Itinerary: " + itineraryTitle
                + ". Affected stops: " + stops
                + ". SMS destination: " + destination
                + ". Type: " + impact.disruption().type();
    }

    private static String json(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
