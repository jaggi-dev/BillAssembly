package com.billassembly.merchant;

import com.billassembly.merchant.api.dto.CreateApiKeyRequest;
import com.billassembly.merchant.application.ApiKeyService;
import com.billassembly.merchant.application.ApiKeyVerificationService;
import com.billassembly.merchant.application.dto.IssuedApiKey;
import com.billassembly.merchant.application.exceptions.ApiKeyNotFoundException;
import com.billassembly.merchant.application.exceptions.InvalidApiKeyException;
import com.billassembly.merchant.domain.ApiKeyIds;
import com.billassembly.merchant.domain.Merchant;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyLookup;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyRepository;
import com.billassembly.merchant.infrastructure.persistence.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ApiKeyFlowIntegrationTest {

    @Autowired
    MerchantRepository merchants;

    @Autowired
    ApiKeyRepository apiKeys;

    @Autowired
    ApiKeyService apiKeyService;

    @Autowired
    ApiKeyVerificationService verification;

    @Test
    void createVerifyReplaceAndRevoke() {
        Merchant merchant = merchants.saveAndFlush(new Merchant("Indus Test Traders", "Indus Traders",
                "proprietorship", "5411", "AAAPI1234T", null, "29", "ops@indus.example.com", null, null,
                "1 Test Road", null, "Bengaluru", "KA", "560001", "IN", "INR", "active"));
        UUID merchantId = merchant.getId();
        CreateApiKeyRequest secretTest = new CreateApiKeyRequest("secret", "test");

        IssuedApiKey first = apiKeyService.create(merchantId, secretTest);
        ApiKeyLookup verified = verification.verify(first.secret());
        assertThat(verified.merchantId()).isEqualTo(merchantId);
        assertThat(verified.mode()).isEqualTo("test");
        assertThat(verified.type()).isEqualTo("secret");
        assertThat(verified.keyId()).isEqualTo(first.apiKey().getId());

        IssuedApiKey second = apiKeyService.create(merchantId, secretTest);
        IssuedApiKey live = apiKeyService.create(merchantId, new CreateApiKeyRequest("secret", "live"));
        assertThatThrownBy(() -> verification.verify(first.secret())).isInstanceOf(InvalidApiKeyException.class);
        assertThat(verification.verify(second.secret()).keyId()).isEqualTo(second.apiKey().getId());
        assertThat(verification.verify(live.secret()).mode()).isEqualTo("live");
        assertThat(apiKeyService.list(merchantId)).hasSize(3);
        assertThat(apiKeys.countByMerchantIdAndRevokedAtIsNull(merchantId)).isEqualTo(2);
        assertThat(apiKeys.findAll()).noneMatch(key -> key.getKeyHash().equals(second.secret()));

        String secondId = ApiKeyIds.format(second.apiKey().getId());
        apiKeyService.revoke(merchantId.toString(), secondId);
        Instant revokedAt = apiKeys.findById(second.apiKey().getId()).orElseThrow().getRevokedAt();
        assertThat(revokedAt).isNotNull();

        apiKeyService.revoke(merchantId.toString(), secondId);
        assertThat(apiKeys.findById(second.apiKey().getId()).orElseThrow().getRevokedAt()).isEqualTo(revokedAt);
        assertThatThrownBy(() -> verification.verify(second.secret())).isInstanceOf(InvalidApiKeyException.class);
        assertThat(verification.verify(live.secret()).merchantId()).isEqualTo(merchantId);

        assertThatThrownBy(() -> apiKeyService.revoke(UUID.randomUUID().toString(), secondId))
                .isInstanceOf(ApiKeyNotFoundException.class);
    }
}
