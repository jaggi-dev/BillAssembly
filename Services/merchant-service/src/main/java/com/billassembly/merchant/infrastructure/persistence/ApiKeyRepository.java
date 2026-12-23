package com.billassembly.merchant.infrastructure.persistence;

import com.billassembly.merchant.domain.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    long countByMerchantIdAndRevokedAtIsNull(UUID merchantId);
}
