package com.billassembly.merchant.domain;

import com.billassembly.merchant.domain.reference.ApiKeyMode;
import com.billassembly.merchant.domain.reference.ApiKeyType;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public final class ApiKeyGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int RANDOM_BYTES = 32;

    private ApiKeyGenerator() {
    }

    public static String prefix(ApiKeyType type, ApiKeyMode mode) {
        return type.shortCode() + "_" + mode.code() + "_";
    }

    public static String generate(String prefix, String pan) {
        byte[] random = new byte[RANDOM_BYTES];
        RANDOM.nextBytes(random);

        MessageDigest digest = sha256();
        digest.update(random);
        digest.update(pan.getBytes(StandardCharsets.UTF_8));

        return prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(digest.digest());
    }

    public static String hash(String key) {
        return HexFormat.of().formatHex(sha256().digest(key.getBytes(StandardCharsets.UTF_8)));
    }

    public static String last4(String key) {
        return key.substring(key.length() - 4);
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
