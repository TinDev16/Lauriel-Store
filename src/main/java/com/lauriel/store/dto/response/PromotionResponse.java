package com.lauriel.store.dto.response;

import com.lauriel.store.entity.CategoryPromotionRate;
import com.lauriel.store.entity.enums.ActiveStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PromotionResponse(
    Long promotionId,
    String promotionName,
    String description,
    BigDecimal discountPercent,
    LocalDateTime startDate,
    LocalDateTime endDate,
    ActiveStatus status,
    List<CategoryPromotionRate> categoryRates
) {}
