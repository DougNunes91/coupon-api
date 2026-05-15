package com.douglas.couponapi.infrastructure.persistence;

import com.douglas.couponapi.domain.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    @Query("select c from Coupon c where c.deletedAt is null")
    List<Coupon> findAllActive();

    @Query("select c from Coupon c where c.id = :id and c.deletedAt is null")
    Optional<Coupon> findActiveById(UUID id);
}
