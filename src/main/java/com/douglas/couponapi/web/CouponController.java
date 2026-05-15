package com.douglas.couponapi.web;

import com.douglas.couponapi.application.CouponService;
import com.douglas.couponapi.domain.Coupon;
import com.douglas.couponapi.web.dto.CouponResponse;
import com.douglas.couponapi.web.dto.CreateCouponRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@Tag(name = "Coupon", description = "Coupon management endpoints")
public class CouponController {

    private final CouponService service;

    public CouponController(CouponService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a new coupon")
    public ResponseEntity<CouponResponse> create(@Valid @RequestBody CreateCouponRequest request) {
        Coupon created = service.create(
                request.code(),
                request.description(),
                request.discountValue(),
                request.expirationDate(),
                request.publishedOrFalse());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(CouponResponse.from(created));
    }

    @GetMapping
    @Operation(summary = "List all active (non-deleted) coupons")
    public List<CouponResponse> list() {
        return service.listActive().stream().map(CouponResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a coupon by id (active only)")
    public CouponResponse getById(@PathVariable UUID id) {
        return CouponResponse.from(service.findById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a coupon by id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
