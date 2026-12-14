package com.mailcraft.dto.response;

import com.mailcraft.enums.EmailTone;

public record EmailGenerationResponse(

        String recipientName,

        EmailTone tone,

        String subject,

        String emailBody,

        long aiResponseTimeMs

) {
}

