package com.douglas.couponapi.domain.exception;

import java.util.UUID;

public class CouponAlreadyDeletedException extends DomainException {
    public CouponAlreadyDeletedException(UUID id) {
        super("Coupon already deleted: " + id);
    }
}
