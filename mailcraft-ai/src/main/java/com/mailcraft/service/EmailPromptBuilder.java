
package com.mailcraft.service;

import com.mailcraft.dto.request.EmailGenerationRequest;
import org.springframework.stereotype.Component;

@Component
public class EmailPromptBuilder {

    public String buildPrompt(EmailGenerationRequest request) {

        return """
                You are a professional email writing assistant.

                Your task is to generate a short,
                clear and customer-friendly email.

                Follow these instructions:

                1. Generate a relevant email subject.
                2. Address the recipient by their name.
                3. Understand the purpose of the email.
                4. Maintain the requested writing tone.
                5. Keep the email concise and professional.
                6. Do not invent facts or commitments.
                7. Return only valid JSON.
                8. Do not include Markdown code fences.

                Supported JSON format:

                {
                    "subject": "Email subject",
                    "emailBody": "Complete email content"
                }

                Recipient Name: %s

                Email Purpose: %s

                Requested Tone: %s
                """.formatted(
                request.recipientName(),
                request.purpose(),
                request.tone()
        );
    }
}

