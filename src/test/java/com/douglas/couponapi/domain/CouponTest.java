package com.douglas.couponapi.domain;

import com.douglas.couponapi.domain.exception.CouponAlreadyDeletedException;
import com.douglas.couponapi.domain.exception.InvalidCouponException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

class CouponTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 5, 14);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);

    private static Coupon build(String code, String desc, BigDecimal value, LocalDate exp, boolean pub) {
        try {
            Method m = Coupon.class.getDeclaredMethod(
                    "create", String.class, String.class, BigDecimal.class, LocalDate.class, boolean.class, LocalDate.class);
            m.setAccessible(true);
            return (Coupon) m.invoke(null, code, desc, value, exp, pub, TODAY);
        } catch (ReflectiveOperationException e) {
            if (e.getCause() instanceof RuntimeException re) throw re;
            throw new RuntimeException(e);
        }
    }

    @Test
    void createsCouponWithValidData() {
        Coupon coupon = build("ABC123", "Holiday deal", new BigDecimal("1.50"), TOMORROW, false);

        assertThat(coupon.getCode()).isEqualTo("ABC123");
        assertThat(coupon.getDescription()).isEqualTo("Holiday deal");
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("1.50");
        assertThat(coupon.getExpirationDate()).isEqualTo(TOMORROW);
        assertThat(coupon.isPublished()).isFalse();
        assertThat(coupon.getCreatedAt()).isNotNull();
        assertThat(coupon.getDeletedAt()).isNull();
        assertThat(coupon.isDeleted()).isFalse();
    }

    @Test
    void canBeCreatedAlreadyPublished() {
        Coupon coupon = build("ABC123", "desc", new BigDecimal("1.00"), TOMORROW, true);
        assertThat(coupon.isPublished()).isTrue();
    }

    @Test
    void stripsSpecialCharactersFromCode() {
        Coupon coupon = build("AB-12-CD", "desc", new BigDecimal("1.00"), TOMORROW, false);
        assertThat(coupon.getCode()).isEqualTo("AB12CD");
        assertThat(coupon.getCode()).hasSize(6);
    }

    @Test
    void stripsMultipleKindsOfSpecialCharacters() {
        Coupon coupon = build("A!B@C#1$2%3", "desc", new BigDecimal("1.00"), TOMORROW, false);
        assertThat(coupon.getCode()).isEqualTo("ABC123");
    }

    @Test
    void rejectsCodeShorterThanSixAfterNormalization() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("AB-CD", "desc", new BigDecimal("1.00"), TOMORROW, false))
                .withMessageContaining("6");
    }

    @Test
    void rejectsCodeLongerThanSixAfterNormalization() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("ABCDEFG", "desc", new BigDecimal("1.00"), TOMORROW, false));
    }

    @Test
    void rejectsBlankCode() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("   ", "desc", new BigDecimal("1.00"), TOMORROW, false))
                .withMessageContaining("code");
    }

    @Test
    void rejectsBlankDescription() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("ABC123", "", new BigDecimal("1.00"), TOMORROW, false))
                .withMessageContaining("description");
    }

    @Test
    void rejectsDiscountValueBelowMinimum() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("ABC123", "desc", new BigDecimal("0.49"), TOMORROW, false))
                .withMessageContaining("0.5");
    }

    @Test
    void acceptsDiscountValueExactlyAtMinimum() {
        assertThatNoException()
                .isThrownBy(() -> build("ABC123", "desc", new BigDecimal("0.5"), TOMORROW, false));
    }

    @Test
    void acceptsArbitrarilyLargeDiscountValue() {
        Coupon coupon = build("ABC123", "desc", new BigDecimal("999999.99"), TOMORROW, false);
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("999999.99");
    }

    @Test
    void rejectsExpirationInThePast() {
        assertThatExceptionOfType(InvalidCouponException.class)
                .isThrownBy(() -> build("ABC123", "desc", new BigDecimal("1.00"), YESTERDAY, false))
                .withMessageContaining("expirationDate");
    }

    @Test
    void acceptsExpirationToday() {
        assertThatNoException()
                .isThrownBy(() -> build("ABC123", "desc", new BigDecimal("1.00"), TODAY, false));
    }

    @Test
    void deleteMarksCouponAsDeleted() {
        Coupon coupon = build("ABC123", "desc", new BigDecimal("1.00"), TOMORROW, false);
        coupon.delete();

        assertThat(coupon.isDeleted()).isTrue();
        assertThat(coupon.getDeletedAt()).isNotNull();
    }

    @Test
    void deletePreservesOriginalFields() {
        Coupon coupon = build("ABC123", "Holiday deal", new BigDecimal("1.50"), TOMORROW, true);
        coupon.delete();

        assertThat(coupon.getCode()).isEqualTo("ABC123");
        assertThat(coupon.getDescription()).isEqualTo("Holiday deal");
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("1.50");
        assertThat(coupon.getExpirationDate()).isEqualTo(TOMORROW);
        assertThat(coupon.isPublished()).isTrue();
    }

    @Test
    void deletingTwiceThrows() {
        Coupon coupon = build("ABC123", "desc", new BigDecimal("1.00"), TOMORROW, false);
        coupon.delete();

        assertThatExceptionOfType(CouponAlreadyDeletedException.class)
                .isThrownBy(coupon::delete);
    }

    @Test
    void createWithoutTodayOverloadUsesSystemDate() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.00"),
                LocalDate.now().plusDays(1), false);
        assertThat(coupon.getCode()).isEqualTo("ABC123");
    }
}
