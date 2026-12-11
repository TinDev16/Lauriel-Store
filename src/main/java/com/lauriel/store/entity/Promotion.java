package com.lauriel.store.entity;

import com.lauriel.store.entity.enums.ActiveStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "promotions")
@Getter
@Setter
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id")
    private Long promotionId;

    @Column(name = "promotion_name", length = 200, nullable = false)
    private String promotionName;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(
        name = "discount_percent",
        precision = 5,
        scale = 2,
        nullable = false
    )
    private BigDecimal discountPercent;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "category_rates")
    private List<CategoryPromotionRate> categoryRates;

    @Column(
        name = "start_date",
        columnDefinition = "datetime",
        nullable = false
    )
    private LocalDateTime startDate;

    @Column(name = "end_date", columnDefinition = "datetime", nullable = false)
    private LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ActiveStatus status = ActiveStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private PromotionCampaign campaign;

    @OneToMany(mappedBy = "promotion", fetch = FetchType.LAZY)
    private List<PromotionProduct> promotionProducts = new ArrayList<>();

    public List<CategoryPromotionRate> getCategoryRates() {
        return categoryRates == null ? List.of() : categoryRates;
    }

    public BigDecimal discountPercentFor(Category category) {
        var rate = categoryDiscount(category);
        return rate == null ? discountPercent : rate;
    }

    public BigDecimal categoryDiscount(Category category) {
        if (category != null && categoryRates != null) {
            Long categoryId = category.getCategoryId();
            for (var rate : categoryRates) {
                if (rate.categoryId().equals(categoryId)) return rate.discountPercent();
            }
        }
        return null;
    }
}
