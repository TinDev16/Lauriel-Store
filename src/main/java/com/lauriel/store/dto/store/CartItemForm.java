package com.lauriel.store.dto.store;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemForm(
    @Positive Long variantId,
    @NotNull @Positive Integer quantity
) {}
