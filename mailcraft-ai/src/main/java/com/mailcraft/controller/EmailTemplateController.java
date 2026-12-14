
package com.mailcraft.controller;

import com.mailcraft.dto.request.EmailGenerationRequest;
import com.mailcraft.dto.response.ApiResponse;
import com.mailcraft.dto.response.EmailGenerationResponse;
import com.mailcraft.service.EmailGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/emails")
public class EmailTemplateController {

    private final EmailGenerationService emailGenerationService;

    public EmailTemplateController(
            EmailGenerationService emailGenerationService
    ) {
        this.emailGenerationService = emailGenerationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<EmailGenerationResponse>> generateEmail(
            @Valid @RequestBody EmailGenerationRequest request
    ) {

        EmailGenerationResponse response =
                emailGenerationService.generateEmail(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Email generated successfully",
                        response
                )
        );
    }
}
