package com.billassembly.merchant.api;

import com.billassembly.merchant.application.ApiKeyVerificationService;
import com.billassembly.merchant.domain.ApiKeyGenerator;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyLookup;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalApiKeyController.class)
@Import(ApiKeyVerificationService.class)
class InternalApiKeyControllerTest {

    private static final String KEY = "sk_test_" + "A".repeat(39) + "9fQ2";
    private static final UUID KEY_ID = UUID.randomUUID();
    private static final UUID MERCHANT_ID = UUID.randomUUID();

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ApiKeyRepository apiKeys;

    private void stored(String key, Instant revokedAt, String merchantStatus) {
        String hash = ApiKeyGenerator.hash(key);
        when(apiKeys.findForVerification(hash)).thenReturn(Optional.of(new ApiKeyLookup(
                KEY_ID, MERCHANT_ID, "secret", "test", "sk_test_", "9fQ2", hash, revokedAt, merchantStatus)));
    }

    private ResultActions verifyKey(String key) throws Exception {
        return mvc.perform(post("/internal/api-keys/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"api_key\": \"" + key + "\" }"));
    }

    private String rejection(String key) throws Exception {
        return verifyKey(key)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("invalid_api_key"))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void validKeyReturnsItsMerchantAndMode() throws Exception {
        stored(KEY, null, "active");
        verifyKey(KEY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.merchant_id").value(MERCHANT_ID.toString()))
                .andExpect(jsonPath("$.mode").value("test"))
                .andExpect(jsonPath("$.key_type").value("secret"))
                .andExpect(jsonPath("$.key_id").value("key_" + KEY_ID))
                .andExpect(jsonPath("$.key_hash").doesNotExist());
    }

    @Test
    void everyFailureGetsTheSameAnswer() throws Exception {
        String unknown = rejection(KEY);

        stored(KEY, Instant.now(), "active");
        String revoked = rejection(KEY);

        stored(KEY, null, "suspended");
        String suspended = rejection(KEY);

        stored(KEY, null, "closed");
        String closed = rejection(KEY);

        String notAKey = rejection("hello");

        assertThat(revoked).isEqualTo(unknown);
        assertThat(suspended).isEqualTo(unknown);
        assertThat(closed).isEqualTo(unknown);
        assertThat(notAKey).isEqualTo(unknown);
        assertThat(unknown).doesNotContain("9fQ2").doesNotContain("suspended").doesNotContain("revoked");
    }

    @Test
    void textThatIsNotAKeyNeverReachesTheDatabase() throws Exception {
        rejection("sk_test_tooshort");
        rejection("xx_test_" + "A".repeat(43));
        rejection("sk_prod_" + "A".repeat(43));
        rejection(KEY + "A");
        verify(apiKeys, never()).findForVerification(any());
    }

    @Test
    void missingApiKeyIsABadRequest() throws Exception {
        mvc.perform(post("/internal/api-keys/verify").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.errors[0].field").value("api_key"));
    }
}
