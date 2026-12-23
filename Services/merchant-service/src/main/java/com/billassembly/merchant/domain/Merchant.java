package com.billassembly.merchant.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "merchants", schema = "merchant")
public class Merchant implements Persistable<UUID> {

    @Id
    private UUID id;

    @Generated
    @Column(name = "merchant_code", insertable = false, updatable = false)
    private String merchantCode;

    @Column(name = "legal_name", nullable = false)
    private String legalName;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "business_type", nullable = false)
    private String businessType;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "mcc", length = 4, nullable = false)
    private String mcc;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "pan", length = 10, nullable = false)
    private String pan;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "gstin", length = 15)
    private String gstin;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "state_code", length = 2)
    private String stateCode;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "website")
    private String website;

    @Column(name = "address_line1", nullable = false)
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "state", nullable = false)
    private String state;

    @Column(name = "postal_code", nullable = false)
    private String postalCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "country", length = 2, nullable = false)
    private String country;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "default_currency", length = 3, nullable = false)
    private String defaultCurrency;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Transient
    private boolean isNew = true;

    protected Merchant() {
    }

    public Merchant(String legalName, String displayName, String businessType, String mcc,
                    String pan, String gstin, String stateCode, String email, String phone,
                    String website, String addressLine1, String addressLine2, String city,
                    String state, String postalCode, String country, String defaultCurrency,
                    String status) {
        this.id = UuidV7.generate();
        this.legalName = legalName;
        this.displayName = displayName;
        this.businessType = businessType;
        this.mcc = mcc;
        this.pan = pan;
        this.gstin = gstin;
        this.stateCode = stateCode;
        this.email = email;
        this.phone = phone;
        this.website = website;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.defaultCurrency = defaultCurrency;
        this.status = status;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }

    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew; }

    public String getMerchantCode() { return merchantCode; }
    public String getLegalName() { return legalName; }
    public String getDisplayName() { return displayName; }
    public String getBusinessType() { return businessType; }
    public String getMcc() { return mcc; }
    public String getPan() { return pan; }
    public String getGstin() { return gstin; }
    public String getStateCode() { return stateCode; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getWebsite() { return website; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public String getDefaultCurrency() { return defaultCurrency; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
