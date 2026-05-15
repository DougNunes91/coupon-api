package com.douglas.couponapi.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request payload to create a coupon")
public record CreateCouponRequest(
        @NotBlank
        @Schema(example = "ABC123", description = "Alphanumeric code; special characters are stripped before persisting")
        String code,

        @NotBlank
        @Schema(example = "Black Friday 10% off")
        String description,

        @NotNull
        @Schema(example = "10.50", description = "Discount value, minimum 0.5")
        BigDecimal discountValue,

        @NotNull
        @Schema(example = "2026-12-31", description = "Expiration date; must not be in the past")
        LocalDate expirationDate,

        @Schema(example = "true", description = "Whether the coupon is already published")
        Boolean published
) {
    public boolean publishedOrFalse() {
        return Boolean.TRUE.equals(published);
    }
}
