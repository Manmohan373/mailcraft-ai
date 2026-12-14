package com.mailcraft.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mailcraft.enums.EmailTone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmailGenerationRequest(

        @NotBlank(message = "Purpose is required")
        @Size(max = 500, message = "Purpose cannot exceed 500 characters")
        String purpose,

        @JsonProperty("recipient_name")
        @NotBlank(message = "Recipient name is required")
        @Size(max = 100, message = "Recipient name cannot exceed 100 characters")
        String recipientName,

        @NotNull(message = "Email tone is required")
        EmailTone tone

) {
}

