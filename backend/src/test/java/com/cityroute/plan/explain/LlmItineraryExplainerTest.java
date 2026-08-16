package com.cityroute.plan.explain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LlmItineraryExplainerTest {

    @Test
    void extractsTheFirstContentField() {
        String json = """
                {"choices":[{"message":{"role":"assistant","content":"Walk to Trinity first."}}]}
                """;
        assertThat(LlmItineraryExplainer.extractContent(json)).isEqualTo("Walk to Trinity first.");
    }
}
