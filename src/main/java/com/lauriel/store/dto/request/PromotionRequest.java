package com.lauriel.store.dto.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lauriel.store.entity.CategoryPromotionRate;
import com.lauriel.store.entity.enums.ActiveStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

public record PromotionRequest(
    @NotBlank @Size(max = 200) String promotionName,
    String description,
    @NotNull
    @Positive
    @DecimalMax("100")
    @Digits(integer = 3, fraction = 2)
    BigDecimal discountPercent,
    @NotNull LocalDateTime startDate,
    @NotNull LocalDateTime endDate,
    @NotNull ActiveStatus status,
    List<@NotNull @Valid CategoryPromotionRate> categoryRates
) {
    public PromotionRequest(
        String promotionName,
        String description,
        BigDecimal discountPercent,
        LocalDateTime startDate,
        LocalDateTime endDate,
        ActiveStatus status
    ) {
        this(promotionName, description, discountPercent, startDate, endDate, status, null);
    }

    @AssertTrue(message = "description vượt quá giới hạn TEXT")
    @JsonIgnore
    public boolean isDescriptionWithinStorageLimit() {
        return (
            description == null ||
            description.getBytes(StandardCharsets.UTF_8).length <= 65535
        );
    }

    @AssertTrue(message = "startDate phải trước endDate")
    @JsonIgnore
    public boolean isTimeRangeValid() {
        return (
            startDate == null || endDate == null || startDate.isBefore(endDate)
        );
    }

    @JsonAnySetter
    public void rejectUnsupportedField(String name, Object value) {
        throw new IllegalArgumentException("Trường dữ liệu không được hỗ trợ");
    }
}
