package com.billassembly.merchant.api;

import com.billassembly.merchant.api.dto.ApiKeyVerifiedResponse;
import com.billassembly.merchant.api.dto.VerifyApiKeyRequest;
import com.billassembly.merchant.application.ApiKeyVerificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/api-keys")
public class InternalApiKeyController {

    private final ApiKeyVerificationService verificationService;

    public InternalApiKeyController(ApiKeyVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping("/verify")
    public ApiKeyVerifiedResponse verify(@Valid @RequestBody VerifyApiKeyRequest request) {
        return ApiKeyVerifiedResponse.from(verificationService.verify(request.apiKey()));
    }
}
