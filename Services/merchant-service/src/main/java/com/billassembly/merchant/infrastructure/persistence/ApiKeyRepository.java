package com.billassembly.merchant.infrastructure.persistence;

import com.billassembly.merchant.domain.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    long countByMerchantIdAndRevokedAtIsNull(UUID merchantId);

    List<ApiKey> findByMerchantIdOrderByCreatedAtDesc(UUID merchantId);

    @Modifying
    @Query("""
            update ApiKey k set k.revokedAt = :revokedAt
            where k.merchantId = :merchantId
              and k.type = :type
              and k.mode = :mode
              and k.revokedAt is null
            """)
    int revokeActiveKeys(@Param("merchantId") UUID merchantId,
                         @Param("type") String type,
                         @Param("mode") String mode,
                         @Param("revokedAt") Instant revokedAt);

    boolean existsByIdAndMerchantId(UUID id, UUID merchantId);

    @Modifying
    @Query("""
            update ApiKey k set k.revokedAt = :revokedAt
            where k.id = :id
              and k.merchantId = :merchantId
              and k.revokedAt is null
            """)
    int revoke(@Param("id") UUID id,
               @Param("merchantId") UUID merchantId,
               @Param("revokedAt") Instant revokedAt);

    @Query("""
            select new com.billassembly.merchant.infrastructure.persistence.ApiKeyLookup(
                k.id, k.merchantId, k.type, k.mode, k.prefix, k.last4, k.keyHash, k.revokedAt, m.status)
            from ApiKey k join Merchant m on m.id = k.merchantId
            where k.keyHash = :keyHash
            """)
    Optional<ApiKeyLookup> findForVerification(@Param("keyHash") String keyHash);
}
