package com.lauriel.store.entity;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CategoryPromotionRate(
    @NotNull @Positive Long categoryId,
    @NotNull @Positive @DecimalMax("100") @Digits(integer = 3, fraction = 2)
    BigDecimal discountPercent
) {}
