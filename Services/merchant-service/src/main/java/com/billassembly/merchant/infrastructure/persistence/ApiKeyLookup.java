package com.billassembly.merchant.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

public record ApiKeyLookup(
        UUID keyId,
        UUID merchantId,
        String type,
        String mode,
        String prefix,
        String last4,
        String keyHash,
        Instant revokedAt,
        String merchantStatus
) {
    @Override
    public String toString() {
        return "ApiKeyLookup[" + prefix + "..." + last4 + "]";
    }
}
