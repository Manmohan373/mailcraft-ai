package com.mailcraft.service;

import com.mailcraft.client.OpenAIClient;
import com.mailcraft.dto.request.EmailGenerationRequest;
import com.mailcraft.dto.response.EmailGenerationResponse;
import com.mailcraft.exception.AiServiceException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Service
public class EmailGenerationService {

    private final EmailPromptBuilder promptBuilder;
    private final OpenAIClient openAIClient;
    private final ObjectMapper objectMapper;

    public EmailGenerationService(
            EmailPromptBuilder promptBuilder,
            OpenAIClient openAIClient,
            ObjectMapper objectMapper
    ) {
        this.promptBuilder = promptBuilder;
        this.openAIClient = openAIClient;
        this.objectMapper = objectMapper;
    }

    public EmailGenerationResponse generateEmail(
            EmailGenerationRequest request
    ) {

        // 1. Build AI prompt
        String prompt = promptBuilder.buildPrompt(request);

        // 2. Measure only the AI provider call
        long startTime = System.nanoTime();

        String aiResponse;

        try {
            aiResponse = openAIClient.generateContent(prompt);
        } finally {
            // Timing can be recorded here if we later add metrics.
        }

        long endTime = System.nanoTime();

        long responseTimeMs = TimeUnit.NANOSECONDS.toMillis(
                endTime - startTime
        );

        // 3. Parse AI-generated JSON
        JsonNode generatedContent;

        try {
            generatedContent = objectMapper.readTree(aiResponse);
        } catch (Exception ex) {
            throw new AiServiceException(
                    "AI provider returned an invalid JSON response",
                    ex
            );
        }

        // 4. Extract email subject and body
        String subject = generatedContent.path("subject").asText();
        String emailBody = generatedContent.path("emailBody").asText();

        if (subject.isBlank() || emailBody.isBlank()) {
            throw new AiServiceException(
                    "AI provider returned incomplete email content"
            );
        }

        // 5. Construct application response
        return new EmailGenerationResponse(
                request.recipientName(),
                request.tone(),
                subject,
                emailBody,
                responseTimeMs
        );
    }
}
