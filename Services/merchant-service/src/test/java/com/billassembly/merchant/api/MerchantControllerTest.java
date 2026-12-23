package com.billassembly.merchant.api;

import com.billassembly.merchant.application.MerchantService;
import com.billassembly.merchant.domain.Merchant;
import com.billassembly.merchant.infrastructure.persistence.MerchantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MerchantController.class)
@Import(MerchantService.class)
class MerchantControllerTest {

    private static final String VALID = """
            { "legal_name": "Asha Stores Pvt Ltd", "display_name": "Asha Stores",
              "business_type": "private_limited", "mcc": "5411",
              "pan": "AAACA1234F", "gstin": "29AAACA1234F1Z5", "state_code": "29",
              "email": "ops@ashastores.in", "phone": "+919876543210",
              "website": "https://ashastores.in",
              "address": { "line1": "12 MG Road", "city": "Bengaluru",
                           "state": "KA", "postal_code": "560001" },
              "country": "IN", "default_currency": "INR" }
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    MerchantRepository repository;

    @BeforeEach
    void saveReturnsWhatItGets() {
        when(repository.saveAndFlush(any(Merchant.class))).thenAnswer(call -> call.getArgument(0));
    }

    private ResultActions postBody(String json) throws Exception {
        return mvc.perform(post("/v1/merchants").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsMerchant() throws Exception {
        postBody(VALID)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("active"))
                .andExpect(jsonPath("$.created_at").isNotEmpty());
    }

    @Test
    void rejectsValuesThatAreNotInTheLookupTables() throws Exception {
        String bad = VALID
                .replace("\"IN\"", "\"US\"")
                .replace("\"INR\"", "\"inr\"")
                .replace("\"private_limited\"", "\"company\"")
                .replace("\"5411\"", "\"1234\"")
                .replace("\"KA\"", "\"XX\"");
        postBody(bad)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.errors.length()").value(5))
                .andExpect(jsonPath("$.errors[0].field").value("address.state"))
                .andExpect(jsonPath("$.errors[0].code").value("invalid_value"))
                .andExpect(jsonPath("$.errors[1].field").value("business_type"))
                .andExpect(jsonPath("$.errors[2].field").value("country"))
                .andExpect(jsonPath("$.errors[2].message").value("must be one of: IN"))
                .andExpect(jsonPath("$.errors[3].field").value("default_currency"))
                .andExpect(jsonPath("$.errors[4].field").value("mcc"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsBadFormats() throws Exception {
        postBody(VALID.replace("AAACA1234F\"", "aaaca1234f\"").replace("560001", "56001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("address.postal_code"))
                .andExpect(jsonPath("$.errors[1].field").value("pan"))
                .andExpect(jsonPath("$.errors[1].code").value("invalid_format"));
    }

    @Test
    void rejectsGstinThatDoesNotContainThePan() throws Exception {
        postBody(VALID.replace("\"AAACA1234F\"", "\"BBBCB1234F\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("gstin_pan_mismatch"))
                .andExpect(jsonPath("$.errors[0].field").value("gstin"));
    }

    @Test
    void rejectsStateCodeThatDoesNotMatchGstin() throws Exception {
        postBody(VALID.replace("\"state_code\": \"29\"", "\"state_code\": \"27\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("gstin_pan_mismatch"))
                .andExpect(jsonPath("$.errors[0].field").value("state_code"));
    }

    @Test
    void rejectsUnknownFields() throws Exception {
        postBody(VALID.replace("{ \"legal_name\"", "{ \"status\": \"closed\", \"legal_name\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"));
    }

    @Test
    void duplicatePanIsConflict() throws Exception {
        when(repository.existsByPan("AAACA1234F")).thenReturn(true);
        postBody(VALID)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("merchant_already_exists"));
    }

    @Test
    void listsMerchants() throws Exception {
        Merchant merchant = new Merchant("Asha Stores Pvt Ltd", "Asha Stores", "private_limited", "5411",
                "AAACA1234F", "29AAACA1234F1Z5", "29", "ops@ashastores.in", "+919876543210",
                "https://ashastores.in", "12 MG Road", null, "Bengaluru", "KA", "560001", "IN", "INR",
                "active");
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(merchant));

        mvc.perform(get("/v1/merchants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(merchant.getId().toString()))
                .andExpect(jsonPath("$[0].legal_name").value("Asha Stores Pvt Ltd"))
                .andExpect(jsonPath("$[0].status").value("active"))
                .andExpect(jsonPath("$[0].pan").doesNotExist());
    }
}
