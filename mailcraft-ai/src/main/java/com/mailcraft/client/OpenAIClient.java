
package com.mailcraft.client;


import com.mailcraft.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
public class OpenAIClient {

    private static final Logger log =
            LoggerFactory.getLogger(OpenAIClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public OpenAIClient(
            RestClient openAIRestClient,
            ObjectMapper objectMapper,
            @Value("${openai.api.model}") String model
    ) {
        this.restClient = openAIRestClient;
        this.objectMapper = objectMapper;
        this.model = model;
    }

    public String generateContent(String prompt) {

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "input", prompt,
                "max_output_tokens", 500
        );

        try {

            JsonNode response = restClient.post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new AiServiceException(
                        "Empty response received from AI provider"
                );
            }

            return extractOutputText(response);

        } catch (RestClientException ex) {
            log.error("OpenAI API request failed", ex);
            throw new AiServiceException(
                    "Failed to communicate with AI provider",
                    ex
            );
        }
    }

    private String extractOutputText(JsonNode response) {

        JsonNode output = response.path("output");

        for (JsonNode item : output) {

            if (!"message".equals(item.path("type").asText())) {
                continue;
            }

            for (JsonNode content : item.path("content")) {

                if ("output_text".equals(
                        content.path("type").asText()
                )) {

                    String text = content.path("text").asText();

                    if (!text.isBlank()) {
                        return text;
                    }
                }
            }
        }

        throw new AiServiceException(
                "AI provider returned no usable text content"
        );
    }
}

