package com.douglas.couponapi.application;

import com.douglas.couponapi.domain.Coupon;
import com.douglas.couponapi.domain.exception.CouponNotFoundException;
import com.douglas.couponapi.infrastructure.persistence.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CouponService {

    private final CouponRepository repository;

    public CouponService(CouponRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Coupon create(
            String code,
            String description,
            BigDecimal discountValue,
            LocalDate expirationDate,
            boolean published) {
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, published);
        return repository.save(coupon);
    }

    @Transactional(readOnly = true)
    public List<Coupon> listActive() {
        return repository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Coupon findById(UUID id) {
        return repository.findActiveById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));
    }

    @Transactional
    public void delete(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));
        coupon.delete();
        repository.save(coupon);
    }
}
