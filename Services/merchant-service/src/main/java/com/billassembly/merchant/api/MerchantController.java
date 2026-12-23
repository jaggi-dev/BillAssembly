package com.billassembly.merchant.api;

import com.billassembly.merchant.api.dto.CreateMerchantRequest;
import com.billassembly.merchant.api.dto.MerchantCreatedResponse;
import com.billassembly.merchant.api.dto.MerchantSummaryResponse;
import com.billassembly.merchant.application.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/v1/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @GetMapping
    public List<MerchantSummaryResponse> list() {
        return merchantService.listMerchants().stream()
                .map(MerchantSummaryResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantCreatedResponse create(@Valid @RequestBody CreateMerchantRequest request) {
        return MerchantCreatedResponse.from(merchantService.onboardNewMerchant(request));
    }
}
