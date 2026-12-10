package com.lauriel.store.entity;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record OrderPromotionTier(
    @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal minOrderAmount,
    @NotNull @Positive @DecimalMax("100") @Digits(integer = 3, fraction = 2)
    BigDecimal discountPercent,
    @Positive @Digits(integer = 12, fraction = 2) BigDecimal maxDiscountAmount
) {}
