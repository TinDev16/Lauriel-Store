package com.lauriel.store.dto.response;

import com.lauriel.store.entity.OrderPromotionTier;
import com.lauriel.store.entity.enums.ActiveStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderPromotionResponse(
    Long orderPromotionId,
    String promotionName,
    String description,
    BigDecimal minOrderAmount,
    BigDecimal discountPercent,
    BigDecimal maxDiscountAmount,
    LocalDateTime startDate,
    LocalDateTime endDate,
    ActiveStatus status,
    List<OrderPromotionTier> additionalTiers
) {}
