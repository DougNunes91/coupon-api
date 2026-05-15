package com.douglas.couponapi.domain;

import com.douglas.couponapi.domain.exception.CouponAlreadyDeletedException;
import com.douglas.couponapi.domain.exception.InvalidCouponException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "coupons")
public class Coupon {

    public static final int CODE_LENGTH = 6;
    public static final BigDecimal MIN_DISCOUNT_VALUE = new BigDecimal("0.5");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = CODE_LENGTH, unique = true)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(name = "discount_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(nullable = false)
    private boolean published;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Coupon() {
    }

    public static Coupon create(
            String rawCode,
            String description,
            BigDecimal discountValue,
            LocalDate expirationDate,
            boolean published) {
        return create(rawCode, description, discountValue, expirationDate, published, LocalDate.now());
    }

    static Coupon create(
            String rawCode,
            String description,
            BigDecimal discountValue,
            LocalDate expirationDate,
            boolean published,
            LocalDate today) {

        requireNonBlank(rawCode, "code is required");
        requireNonBlank(description, "description is required");
        Objects.requireNonNull(discountValue, "discountValue is required");
        Objects.requireNonNull(expirationDate, "expirationDate is required");

        String normalizedCode = normalizeCode(rawCode);
        if (normalizedCode.length() != CODE_LENGTH) {
            throw new InvalidCouponException(
                    "code must contain exactly " + CODE_LENGTH
                            + " alphanumeric characters after removing special characters");
        }

        if (discountValue.compareTo(MIN_DISCOUNT_VALUE) < 0) {
            throw new InvalidCouponException(
                    "discountValue must be at least " + MIN_DISCOUNT_VALUE);
        }

        if (expirationDate.isBefore(today)) {
            throw new InvalidCouponException("expirationDate cannot be in the past");
        }

        Coupon coupon = new Coupon();
        coupon.code = normalizedCode;
        coupon.description = description;
        coupon.discountValue = discountValue;
        coupon.expirationDate = expirationDate;
        coupon.published = published;
        coupon.createdAt = Instant.now();
        return coupon;
    }

    public void delete() {
        if (isDeleted()) {
            throw new CouponAlreadyDeletedException(id);
        }
        this.deletedAt = Instant.now();
    }

    private static String normalizeCode(String raw) {
        return raw.replaceAll("[^A-Za-z0-9]", "");
    }

    private static void requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidCouponException(message);
        }
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public boolean isPublished() {
        return published;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }
}
