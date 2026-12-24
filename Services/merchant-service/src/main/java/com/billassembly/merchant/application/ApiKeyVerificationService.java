package com.billassembly.merchant.application;

import com.billassembly.merchant.application.exceptions.InvalidApiKeyException;
import com.billassembly.merchant.domain.ApiKeyGenerator;
import com.billassembly.merchant.domain.reference.CodedEnum;
import com.billassembly.merchant.domain.reference.MerchantStatus;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyLookup;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

@Service
public class ApiKeyVerificationService {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyVerificationService.class);
    private static final Pattern KEY_FORMAT = Pattern.compile("^(sk|pk)_(test|live)_[A-Za-z0-9_-]{43}$");
    private static final int PREFIX_LENGTH = 8;

    private final ApiKeyRepository apiKeys;

    public ApiKeyVerificationService(ApiKeyRepository apiKeys) {
        this.apiKeys = apiKeys;
    }

    @Transactional(readOnly = true)
    public ApiKeyLookup verify(String presentedKey) {
        if (presentedKey == null || !KEY_FORMAT.matcher(presentedKey).matches()) {
            log.info("API key rejected: not in key format");
            throw new InvalidApiKeyException();
        }

        String hash = ApiKeyGenerator.hash(presentedKey);
        ApiKeyLookup found = apiKeys.findForVerification(hash).orElse(null);

        if (found == null || !sameHash(found.keyHash(), hash)) {
            throw rejected("unknown key", presentedKey);
        }
        if (found.revokedAt() != null) {
            throw rejected("revoked key", presentedKey);
        }
        boolean canTransact = CodedEnum.fromCode(MerchantStatus.class, found.merchantStatus())
                .map(MerchantStatus::canTransact)
                .orElse(false);
        if (!canTransact) {
            throw rejected("merchant is " + found.merchantStatus(), presentedKey);
        }
        return found;
    }

    private static boolean sameHash(String stored, String computed) {
        return MessageDigest.isEqual(
                stored.getBytes(StandardCharsets.UTF_8),
                computed.getBytes(StandardCharsets.UTF_8));
    }

    private static InvalidApiKeyException rejected(String reason, String presentedKey) {
        log.info("API key rejected: {} ({}...{})", reason,
                presentedKey.substring(0, PREFIX_LENGTH), ApiKeyGenerator.last4(presentedKey));
        return new InvalidApiKeyException();
    }
}
