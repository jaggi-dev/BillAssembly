package com.billassembly.merchant.application;

import com.billassembly.merchant.api.dto.CreateApiKeyRequest;
import com.billassembly.merchant.application.dto.IssuedApiKey;
import com.billassembly.merchant.application.exceptions.ApiKeyLimitReachedException;
import com.billassembly.merchant.application.exceptions.ApiKeyNotFoundException;
import com.billassembly.merchant.application.exceptions.MerchantNotActiveException;
import com.billassembly.merchant.application.exceptions.MerchantNotFoundException;
import com.billassembly.merchant.domain.ApiKey;
import com.billassembly.merchant.domain.ApiKeyGenerator;
import com.billassembly.merchant.domain.ApiKeyIds;
import com.billassembly.merchant.domain.Merchant;
import com.billassembly.merchant.domain.reference.ApiKeyMode;
import com.billassembly.merchant.domain.reference.ApiKeyType;
import com.billassembly.merchant.domain.reference.CodedEnum;
import com.billassembly.merchant.domain.reference.MerchantStatus;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyRepository;
import com.billassembly.merchant.infrastructure.persistence.MerchantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApiKeyService {

    static final int MAX_ACTIVE_KEYS = 100;

    private final MerchantRepository merchants;
    private final ApiKeyRepository apiKeys;

    public ApiKeyService(MerchantRepository merchants, ApiKeyRepository apiKeys) {
        this.merchants = merchants;
        this.apiKeys = apiKeys;
    }

    @Transactional
    public IssuedApiKey create(UUID merchantId, CreateApiKeyRequest request) {
        Merchant merchant = merchants.findByIdForUpdate(merchantId)
                .orElseThrow(MerchantNotFoundException::new);

        boolean canTransact = CodedEnum.fromCode(MerchantStatus.class, merchant.getStatus())
                .map(MerchantStatus::canTransact)
                .orElse(false);
        if (!canTransact) {
            throw new MerchantNotActiveException(merchant.getStatus());
        }

        ApiKeyType type = CodedEnum.fromCode(ApiKeyType.class, request.type()).orElseThrow();
        ApiKeyMode mode = CodedEnum.fromCode(ApiKeyMode.class, request.mode()).orElseThrow();

        apiKeys.revokeActiveKeys(merchantId, type.code(), mode.code(), Instant.now());

        if (apiKeys.countByMerchantIdAndRevokedAtIsNull(merchantId) >= MAX_ACTIVE_KEYS) {
            throw new ApiKeyLimitReachedException(MAX_ACTIVE_KEYS);
        }

        String prefix = ApiKeyGenerator.prefix(type, mode);
        String secret = ApiKeyGenerator.generate(prefix, merchant.getPan());

        ApiKey apiKey = new ApiKey(
                merchantId,
                type.code(),
                mode.code(),
                prefix,
                ApiKeyGenerator.hash(secret),
                ApiKeyGenerator.last4(secret),
                merchant.getLegalName());

        return new IssuedApiKey(apiKeys.saveAndFlush(apiKey), secret);
    }

    @Transactional(readOnly = true)
    public List<ApiKey> list(UUID merchantId) {
        if (!merchants.existsById(merchantId)) {
            throw new MerchantNotFoundException();
        }
        return apiKeys.findByMerchantIdOrderByCreatedAtDesc(merchantId);
    }

    @Transactional
    public void revoke(String merchantId, String keyId) {
        UUID merchant = ApiKeyIds.parseUuid(merchantId).orElseThrow(ApiKeyNotFoundException::new);
        UUID key = ApiKeyIds.parse(keyId).orElseThrow(ApiKeyNotFoundException::new);

        if (!apiKeys.existsByIdAndMerchantId(key, merchant)) {
            throw new ApiKeyNotFoundException();
        }
        apiKeys.revoke(key, merchant, Instant.now());
    }
}
