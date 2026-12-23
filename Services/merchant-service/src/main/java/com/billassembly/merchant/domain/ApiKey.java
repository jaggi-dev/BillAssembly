package com.billassembly.merchant.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "api_keys", schema = "merchant")
public class ApiKey implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "merchant_id", nullable = false, updatable = false)
    private UUID merchantId;

    @Column(name = "type", nullable = false, updatable = false)
    private String type;

    @Column(name = "mode", nullable = false, updatable = false)
    private String mode;

    @Column(name = "prefix", nullable = false, updatable = false)
    private String prefix;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "key_hash", length = 64, nullable = false, updatable = false)
    private String keyHash;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "last4", length = 4, nullable = false, updatable = false)
    private String last4;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Transient
    private boolean isNew = true;

    protected ApiKey() {
    }

    public ApiKey(UUID merchantId, String type, String mode, String prefix,
                  String keyHash, String last4, String name) {
        this.id = UuidV7.generate();
        this.merchantId = merchantId;
        this.type = type;
        this.mode = mode;
        this.prefix = prefix;
        this.keyHash = keyHash;
        this.last4 = last4;
        this.name = name;
        this.createdAt = Instant.now();
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public UUID getMerchantId() { return merchantId; }
    public String getType() { return type; }
    public String getMode() { return mode; }
    public String getPrefix() { return prefix; }
    public String getKeyHash() { return keyHash; }
    public String getLast4() { return last4; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
