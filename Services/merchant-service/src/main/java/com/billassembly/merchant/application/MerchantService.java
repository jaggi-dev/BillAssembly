package com.billassembly.merchant.application;

import com.billassembly.merchant.api.dto.AddressRequest;
import com.billassembly.merchant.api.dto.CreateMerchantRequest;
import com.billassembly.merchant.application.checker.GstinChecker;
import com.billassembly.merchant.application.exceptions.MerchantAlreadyExistsException;
import com.billassembly.merchant.domain.Merchant;
import com.billassembly.merchant.domain.reference.MerchantStatus;
import com.billassembly.merchant.infrastructure.persistence.MerchantRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MerchantService {

    private final MerchantRepository merchants;

    public MerchantService(MerchantRepository merchants) {
        this.merchants = merchants;
    }

    @Transactional
    public Merchant onboardNewMerchant(CreateMerchantRequest request) {
        String stateCode = GstinChecker.checkGstin(request.gstin(), request.pan(), request.stateCode());

        if (merchants.existsByPan(request.pan())) {
            throw new MerchantAlreadyExistsException("pan");
        }
        if (request.gstin() != null && merchants.existsByGstin(request.gstin())) {
            throw new MerchantAlreadyExistsException("gstin");
        }

        AddressRequest address = request.address();
        Merchant merchant = new Merchant(
                request.legalName(),
                request.displayName(),
                request.businessType(),
                request.mcc(),
                request.pan(),
                request.gstin(),
                stateCode,
                request.email(),
                request.phone(),
                request.website(),
                address.line1(),
                address.line2(),
                address.city(),
                address.state(),
                address.postalCode(),
                request.country(),
                request.defaultCurrency(),
                MerchantStatus.ACTIVE.code());

        try {
            return merchants.saveAndFlush(merchant);
        } catch (DataIntegrityViolationException e) {
            throw new MerchantAlreadyExistsException("gstin");
        }
    }

    @Transactional(readOnly = true)
    public List<Merchant> listMerchants() {
        return merchants.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
