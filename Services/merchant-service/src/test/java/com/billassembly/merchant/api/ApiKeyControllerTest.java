package com.billassembly.merchant.api;

import com.billassembly.merchant.application.ApiKeyService;
import com.billassembly.merchant.domain.ApiKey;
import com.billassembly.merchant.domain.ApiKeyGenerator;
import com.billassembly.merchant.domain.Merchant;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyRepository;
import com.billassembly.merchant.infrastructure.persistence.MerchantRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApiKeyController.class)
@Import(ApiKeyService.class)
class ApiKeyControllerTest {

    private static final String SECRET_TEST = """
            { "type": "secret", "mode": "test" }
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    MerchantRepository merchants;

    @MockitoBean
    ApiKeyRepository apiKeys;

    private Merchant merchant;

    @BeforeEach
    void activeMerchantExists() {
        merchant = merchantWithStatus("active");
        when(merchants.findByIdForUpdate(merchant.getId())).thenReturn(Optional.of(merchant));
        when(apiKeys.saveAndFlush(any(ApiKey.class))).thenAnswer(call -> call.getArgument(0));
    }

    private static Merchant merchantWithStatus(String status) {
        return new Merchant("Bluebasket Grocers Pvt Ltd", "Bluebasket", "private_limited", "5411",
                "AAACB1234F", "29AAACB1234F1Z5", "29", "ops@bluebasket.example.com", "+919800000001",
                "https://bluebasket.example.com", "12 MG Road", "2nd Floor", "Bengaluru", "KA",
                "560001", "IN", "INR", status);
    }

    private ResultActions postBody(Object merchantId, String json) throws Exception {
        return mvc.perform(post("/v1/merchants/{id}/api-keys", merchantId)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsKeyAndStoresOnlyItsHash() throws Exception {
        String body = postBody(merchant.getId(), SECRET_TEST)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("secret"))
                .andExpect(jsonPath("$.mode").value("test"))
                .andExpect(jsonPath("$.name").value("Bluebasket Grocers Pvt Ltd"))
                .andExpect(jsonPath("$.created_at").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String id = JsonPath.read(body, "$.id");
        String secret = JsonPath.read(body, "$.secret");
        String last4 = JsonPath.read(body, "$.last4");

        assertThat(id).startsWith("key_");
        assertThat(secret).startsWith("sk_test_").hasSize("sk_test_".length() + 43);
        assertThat(secret).doesNotContain("AAACB1234F");
        assertThat(last4).isEqualTo(secret.substring(secret.length() - 4));

        ArgumentCaptor<ApiKey> saved = ArgumentCaptor.forClass(ApiKey.class);
        verify(apiKeys).saveAndFlush(saved.capture());
        ApiKey stored = saved.getValue();
        assertThat(stored.getMerchantId()).isEqualTo(merchant.getId());
        assertThat(stored.getPrefix()).isEqualTo("sk_test_");
        assertThat(stored.getKeyHash()).hasSize(64).isEqualTo(ApiKeyGenerator.hash(secret));
        assertThat(stored.getKeyHash()).isNotEqualTo(secret);
        assertThat(stored.getLast4()).isEqualTo(last4);
        assertThat(stored.getRevokedAt()).isNull();
    }

    @Test
    void prefixFollowsTypeAndMode() throws Exception {
        postBody(merchant.getId(), "{ \"type\": \"publishable\", \"mode\": \"live\" }")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.secret").value(org.hamcrest.Matchers.startsWith("pk_live_")));
    }

    @Test
    void revokesExistingKeyOfSameTypeAndModeBeforeSavingTheNewOne() throws Exception {
        postBody(merchant.getId(), SECRET_TEST).andExpect(status().isCreated());

        InOrder order = inOrder(merchants, apiKeys);
        order.verify(merchants).findByIdForUpdate(merchant.getId());
        order.verify(apiKeys).revokeActiveKeys(eq(merchant.getId()), eq("secret"), eq("test"), any(Instant.class));
        order.verify(apiKeys).saveAndFlush(any(ApiKey.class));
    }

    @Test
    void everyKeyIsDifferent() throws Exception {
        String first = JsonPath.read(postBody(merchant.getId(), SECRET_TEST)
                .andReturn().getResponse().getContentAsString(), "$.secret");
        String second = JsonPath.read(postBody(merchant.getId(), SECRET_TEST)
                .andReturn().getResponse().getContentAsString(), "$.secret");
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void rejectsUnknownTypeAndMode() throws Exception {
        postBody(merchant.getId(), "{ \"type\": \"admin\", \"mode\": \"prod\" }")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0].field").value("mode"))
                .andExpect(jsonPath("$.errors[1].field").value("type"));
        verify(apiKeys, never()).saveAndFlush(any());
    }

    @Test
    void rejectsMissingFields() throws Exception {
        postBody(merchant.getId(), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"));
    }

    @Test
    void rejectsNameBecauseItComesFromTheMerchant() throws Exception {
        postBody(merchant.getId(), "{ \"type\": \"secret\", \"mode\": \"test\", \"name\": \"x\" }")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"));
        verify(apiKeys, never()).saveAndFlush(any());
    }

    @Test
    void unknownMerchantIsNotFound() throws Exception {
        postBody(UUID.randomUUID(), SECRET_TEST)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("merchant_not_found"));
    }

    @Test
    void malformedMerchantIdIsNotFound() throws Exception {
        postBody("not-a-uuid", SECRET_TEST)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("merchant_not_found"));
    }

    @Test
    void suspendedMerchantIsConflict() throws Exception {
        Merchant suspended = merchantWithStatus("suspended");
        when(merchants.findByIdForUpdate(suspended.getId())).thenReturn(Optional.of(suspended));
        postBody(suspended.getId(), SECRET_TEST)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("merchant_not_active"));
        verify(apiKeys, never()).revokeActiveKeys(any(), any(), any(), any());
        verify(apiKeys, never()).saveAndFlush(any());
    }

    @Test
    void hundredActiveKeysIsTheLimit() throws Exception {
        when(apiKeys.countByMerchantIdAndRevokedAtIsNull(merchant.getId())).thenReturn(99L);
        postBody(merchant.getId(), SECRET_TEST).andExpect(status().isCreated());

        when(apiKeys.countByMerchantIdAndRevokedAtIsNull(merchant.getId())).thenReturn(100L);
        postBody(merchant.getId(), SECRET_TEST)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("api_key_limit_reached"));
    }

    @Test
    void listsKeysWithoutSecretOrHash() throws Exception {
        ApiKey key = new ApiKey(merchant.getId(), "secret", "test", "sk_test_",
                ApiKeyGenerator.hash("sk_test_example"), "9fQ2", "Bluebasket Grocers Pvt Ltd");
        when(merchants.existsById(merchant.getId())).thenReturn(true);
        when(apiKeys.findByMerchantIdOrderByCreatedAtDesc(merchant.getId())).thenReturn(List.of(key));

        mvc.perform(get("/v1/merchants/{id}/api-keys", merchant.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("key_" + key.getId()))
                .andExpect(jsonPath("$[0].prefix").value("sk_test_"))
                .andExpect(jsonPath("$[0].last4").value("9fQ2"))
                .andExpect(jsonPath("$[0].revoked_at").isEmpty())
                .andExpect(jsonPath("$[0].secret").doesNotExist())
                .andExpect(jsonPath("$[0].key_hash").doesNotExist());
    }

    @Test
    void listingKeysOfUnknownMerchantIsNotFound() throws Exception {
        mvc.perform(get("/v1/merchants/{id}/api-keys", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("merchant_not_found"));
    }

    @Test
    void revokesKey() throws Exception {
        UUID keyId = UUID.randomUUID();
        when(apiKeys.existsByIdAndMerchantId(keyId, merchant.getId())).thenReturn(true);
        when(apiKeys.revoke(eq(keyId), eq(merchant.getId()), any(Instant.class))).thenReturn(1);

        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", merchant.getId(), "key_" + keyId))
                .andExpect(status().isNoContent());
        verify(apiKeys).revoke(eq(keyId), eq(merchant.getId()), any(Instant.class));
    }

    @Test
    void revokingAgainIsStillNoContent() throws Exception {
        UUID keyId = UUID.randomUUID();
        when(apiKeys.existsByIdAndMerchantId(keyId, merchant.getId())).thenReturn(true);
        when(apiKeys.revoke(eq(keyId), eq(merchant.getId()), any(Instant.class))).thenReturn(0);

        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", merchant.getId(), "key_" + keyId))
                .andExpect(status().isNoContent());
    }

    @Test
    void revokingUnknownOrForeignKeyIsNotFound() throws Exception {
        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", merchant.getId(), "key_" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("api_key_not_found"));
        verify(apiKeys, never()).revoke(any(), any(), any());
    }

    @Test
    void revokingWithMalformedIdsIsNotFound() throws Exception {
        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", merchant.getId(), UUID.randomUUID().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("api_key_not_found"));
        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", merchant.getId(), "key_nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("api_key_not_found"));
        mvc.perform(delete("/v1/merchants/{id}/api-keys/{keyId}", "nope", "key_" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("api_key_not_found"));
        verify(apiKeys, never()).existsByIdAndMerchantId(any(), any());
    }
}
