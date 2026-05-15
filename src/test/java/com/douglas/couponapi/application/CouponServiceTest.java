package com.douglas.couponapi.application;

import com.douglas.couponapi.domain.Coupon;
import com.douglas.couponapi.domain.exception.CouponAlreadyDeletedException;
import com.douglas.couponapi.domain.exception.CouponNotFoundException;
import com.douglas.couponapi.infrastructure.persistence.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository repository;

    @InjectMocks
    private CouponService service;

    private Coupon sample;

    @BeforeEach
    void setUp() {
        sample = Coupon.create("ABC123", "desc", new BigDecimal("1.00"),
                LocalDate.now().plusDays(7), false);
    }

    @Test
    void createPersistsCoupon() {
        when(repository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        Coupon created = service.create("ABC123", "desc", new BigDecimal("1.00"),
                LocalDate.now().plusDays(7), true);

        assertThat(created.getCode()).isEqualTo("ABC123");
        assertThat(created.isPublished()).isTrue();
        verify(repository).save(any(Coupon.class));
    }

    @Test
    void listActiveDelegatesToRepository() {
        when(repository.findAllActive()).thenReturn(List.of(sample));
        assertThat(service.listActive()).containsExactly(sample);
    }

    @Test
    void findByIdReturnsCoupon() {
        UUID id = UUID.randomUUID();
        when(repository.findActiveById(id)).thenReturn(Optional.of(sample));

        assertThat(service.findById(id)).isSameAs(sample);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findActiveById(id)).thenReturn(Optional.empty());

        assertThatExceptionOfType(CouponNotFoundException.class)
                .isThrownBy(() -> service.findById(id));
    }

    @Test
    void deleteMarksAsDeletedAndSaves() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(sample));
        when(repository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        service.delete(id);

        assertThat(sample.isDeleted()).isTrue();
        verify(repository, times(1)).save(sample);
    }

    @Test
    void deleteThrowsWhenCouponMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatExceptionOfType(CouponNotFoundException.class)
                .isThrownBy(() -> service.delete(id));
    }

    @Test
    void deleteAlreadyDeletedCouponThrows() {
        UUID id = UUID.randomUUID();
        sample.delete();
        when(repository.findById(id)).thenReturn(Optional.of(sample));

        assertThatExceptionOfType(CouponAlreadyDeletedException.class)
                .isThrownBy(() -> service.delete(id));
    }
}
