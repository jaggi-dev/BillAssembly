package com.billassembly.merchant.domain;

import java.util.Optional;
import java.util.UUID;

public final class ApiKeyIds {

    private static final String PREFIX = "key_";

    private ApiKeyIds() {
    }

    public static String format(UUID id) {
        return PREFIX + id;
    }

    public static Optional<UUID> parse(String keyId) {
        if (keyId == null || !keyId.startsWith(PREFIX)) {
            return Optional.empty();
        }
        return parseUuid(keyId.substring(PREFIX.length()));
    }

    public static Optional<UUID> parseUuid(String value) {
        if (value == null || value.length() != 36) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
