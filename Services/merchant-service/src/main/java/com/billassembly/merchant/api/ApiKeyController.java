package com.billassembly.merchant.api;

import com.billassembly.merchant.api.dto.ApiKeyCreatedResponse;
import com.billassembly.merchant.api.dto.ApiKeySummaryResponse;
import com.billassembly.merchant.api.dto.CreateApiKeyRequest;
import com.billassembly.merchant.application.ApiKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants/{merchantId}/api-keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    public ApiKeyController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @GetMapping
    public List<ApiKeySummaryResponse> list(@PathVariable("merchantId") UUID merchantId) {
        return apiKeyService.list(merchantId).stream()
                .map(ApiKeySummaryResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiKeyCreatedResponse create(@PathVariable("merchantId") UUID merchantId,
                                        @Valid @RequestBody CreateApiKeyRequest request) {
        return ApiKeyCreatedResponse.from(apiKeyService.create(merchantId, request));
    }

    @DeleteMapping("/{keyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable("merchantId") String merchantId,
                       @PathVariable("keyId") String keyId) {
        apiKeyService.revoke(merchantId, keyId);
    }
}
