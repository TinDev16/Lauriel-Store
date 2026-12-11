package com.lauriel.store.service;

import com.lauriel.store.dto.response.*;
import com.lauriel.store.entity.*;
import com.lauriel.store.entity.enums.*;
import com.lauriel.store.exception.BadRequestException;
import com.lauriel.store.mapper.*;
import com.lauriel.store.repository.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PricingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal(
        "999999999999.99"
    );
    private static final Comparator<OrderPromotionSuggestion> NEXT_ORDER_TIER =
        Comparator.comparing(OrderPromotionSuggestion::minOrderAmount)
            .thenComparing(OrderPromotionSuggestion::discountPercent, Comparator.reverseOrder())
            .thenComparing(OrderPromotionSuggestion::orderPromotionId);
    private final PromotionProductRepository associations;
    private final PromotionVariantRepository variantAssociations;
    private final ProductVariantRepository variants;
    private final OrderPromotionRepository orderPromotions;
    private final PromotionRepository promotions;
    private final ProductRepository products;
    private final Clock clock;

    public PricingService(
        PromotionProductRepository associations,
        PromotionVariantRepository variantAssociations,
        ProductVariantRepository variants,
        OrderPromotionRepository orderPromotions,
        PromotionRepository promotions,
        ProductRepository products,
        @Qualifier("pricingClock") Clock clock
    ) {
        this.associations = associations;
        this.variantAssociations = variantAssociations;
        this.variants = variants;
        this.orderPromotions = orderPromotions;
        this.promotions = promotions;
        this.products = products;
        this.clock = clock;
    }

    public record OrderPromotionCalculation(
        OrderPromotion promotion,
        BigDecimal discount,
        BigDecimal discountPercent
    ) {
        public BigDecimal amountAfter(BigDecimal subtotal) {
            return subtotal.subtract(discount);
        }
    }

    @Transactional(readOnly = true)
    public OrderPromotionCalculation orderPromotion(
        BigDecimal subtotal,
        LocalDateTime now
    ) {
        OrderPromotion best = null;
        OrderPromotionTier bestTier = null;
        BigDecimal bestDiscount = BigDecimal.ZERO.setScale(2);
        for (var promotion : orderPromotions.findEligible(
            ActiveStatus.ACTIVE,
            now,
            subtotal
        )) {
            if (
                !active(
                    promotion.getStatus(),
                    promotion.getStartDate(),
                    promotion.getEndDate(),
                    now
                ) ||
                promotion.getMinOrderAmount().compareTo(subtotal) > 0
            ) continue;
            var tier = promotion.baseTier();
            for (var additional : promotion.getAdditionalTiers()) {
                if (additional.minOrderAmount().compareTo(subtotal) > 0) break;
                tier = additional;
            }
            BigDecimal discount = percent(subtotal, tier.discountPercent()).min(subtotal);
            if (tier.maxDiscountAmount() != null) discount =
                discount.min(tier.maxDiscountAmount());
            discount = discount
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
            int byDiscount = discount.compareTo(bestDiscount);
            int byThreshold = bestTier == null
                ? 0
                : tier.minOrderAmount().compareTo(bestTier.minOrderAmount());
            boolean betterTie = byDiscount == 0 && best != null &&
                (byThreshold > 0 || (byThreshold == 0 &&
                    promotion.getOrderPromotionId() < best.getOrderPromotionId()));
            if (byDiscount > 0 || betterTie) {
                best = promotion;
                bestTier = tier;
                bestDiscount = discount;
            }
        }
        return new OrderPromotionCalculation(
            best, bestDiscount, bestTier == null ? null : bestTier.discountPercent()
        );
    }

    @Transactional(readOnly = true)
    public OrderPromotionSuggestion nextOrderPromotionSuggestion(
        BigDecimal subtotal,
        LocalDateTime now
    ) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var candidates = orderPromotions.findNextTiers(
            ActiveStatus.ACTIVE,
            now,
            subtotal
        );
        OrderPromotionSuggestion next = null;
        for (var promo : candidates) {
            if (!active(promo.getStatus(), promo.getStartDate(), promo.getEndDate(), now)) continue;

            var tier = promo.nextTier(subtotal);
            if (tier == null) continue;
            BigDecimal remaining = tier.minOrderAmount().subtract(subtotal);
            int progress = subtotal
                .multiply(HUNDRED)
                .divide(tier.minOrderAmount(), 0, RoundingMode.DOWN)
                .intValue();
            progress = Math.max(0, Math.min(99, progress));
            var suggestion = new OrderPromotionSuggestion(
                promo.getOrderPromotionId(),
                promo.getPromotionName(),
                promo.getDescription(),
                tier.minOrderAmount(),
                tier.discountPercent(),
                tier.maxDiscountAmount(),
                subtotal,
                remaining,
                progress
            );
            if (next == null || NEXT_ORDER_TIER.compare(suggestion, next) < 0) {
                next = suggestion;
            }
        }
        return next;
    }

    public OrderPromotionSuggestion nextOrderPromotionSuggestion(BigDecimal subtotal) {
        return nextOrderPromotionSuggestion(subtotal, now());
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    @Transactional(readOnly = true)
    public Map<Long, PriceCalculation> priceVariants(
        Collection<ProductVariant> variants,
        LocalDateTime now
    ) {
        var categoryPromotions = variants.isEmpty()
            ? List.<Promotion>of() : categoryPromotions(now);
        Map<Long, List<Promotion>> wholeProduct = new HashMap<>();
        Map<Long, List<Promotion>> selectedVariant = new HashMap<>();
        var productIds = variants
            .stream()
            .map(v -> v.getProduct().getProductId())
            .distinct()
            .toList();
        var variantIds = variants
            .stream()
            .map(ProductVariant::getVariantId)
            .toList();
        Set<String> scoped = new HashSet<>();
        if (!productIds.isEmpty()) {
            variantAssociations
                .findScopes(productIds)
                .forEach(scope ->
                    scoped.add(
                        scope.getPromotionId() + ":" + scope.getProductId()
                    )
                );
            for (var association : associations.findActiveCandidates(
                productIds,
                ActiveStatus.ACTIVE,
                now
            )) {
                Long productId = association.getId().getProductId();
                Long promotionId = association.getId().getPromotionId();
                if (!scoped.contains(promotionId + ":" + productId)) {
                    wholeProduct
                        .computeIfAbsent(productId, ignored ->
                            new ArrayList<>()
                        )
                        .add(association.getPromotion());
                }
            }
        }
        if (!variantIds.isEmpty()) {
            for (var association : variantAssociations.findActiveCandidates(
                variantIds,
                ActiveStatus.ACTIVE,
                now
            )) {
                selectedVariant
                    .computeIfAbsent(
                        association.getId().getVariantId(),
                        ignored -> new ArrayList<>()
                    )
                    .add(association.getPromotion());
            }
        }
        Map<Long, PriceCalculation> prices = new LinkedHashMap<>();
        for (var variant : variants) {
            List<Promotion> candidates = new ArrayList<>(
                wholeProduct.getOrDefault(
                    variant.getProduct().getProductId(),
                    List.of()
                )
            );
            candidates.addAll(
                selectedVariant.getOrDefault(variant.getVariantId(), List.of())
            );
            var product = variant.getProduct();
            for (var promotion : categoryPromotions) {
                if (!scoped.contains(promotion.getPromotionId() + ":" + product.getProductId()) &&
                    promotion.categoryDiscount(product.getCategory()) != null &&
                    !candidates.contains(promotion)) {
                    candidates.add(promotion);
                }
            }
            prices.put(
                variant.getVariantId(),
                bestPrice(variant.getPrice(), candidates, now, variant.getProduct().getCategory())
            );
        }
        return prices;
    }

    private List<Promotion> categoryPromotions(LocalDateTime now) {
        return promotions.findActiveCategoryPromotions(ActiveStatus.ACTIVE, now);
    }

    @Transactional(readOnly = true)
    public Map<Long, PriceCalculation> priceProducts(
        Map<Long, BigDecimal> basePrices,
        LocalDateTime now
    ) {
        Map<Long, List<Promotion>> byProduct = new HashMap<>();
        Map<Long, Category> categories = new HashMap<>();
        if (!basePrices.isEmpty()) {
            for (var association : associations.findActiveCandidates(
                basePrices.keySet(),
                ActiveStatus.ACTIVE,
                now
            )) {
                Long productId = association.getId().getProductId();
                categories.put(productId, association.getProduct().getCategory());
                byProduct
                    .computeIfAbsent(
                        productId,
                        ignored -> new ArrayList<>()
                    )
                    .add(association.getPromotion());
            }
            var categoryPromotions = categoryPromotions(now);
            if (!categoryPromotions.isEmpty()) {
                for (var product : products.findByProductIdIn(basePrices.keySet())) {
                    var category = product.getCategory();
                    for (var promotion : categoryPromotions) {
                        if (promotion.categoryDiscount(category) == null) continue;
                        var candidates = byProduct.computeIfAbsent(product.getProductId(), ignored -> new ArrayList<>());
                        if (!candidates.contains(promotion)) candidates.add(promotion);
                        categories.put(product.getProductId(), category);
                    }
                }
            }
        }
        Map<Long, PriceCalculation> prices = new LinkedHashMap<>();
        basePrices.forEach((productId, basePrice) ->
            prices.put(
                productId,
                bestPrice(
                    basePrice,
                    byProduct.getOrDefault(productId, List.of()),
                    now,
                    categories.get(productId)
                )
            )
        );
        return prices;
    }

    // One joined query fetches all public variants and promotion candidates, keeping detail query count constant.
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> publicVariants(Long productId) {
        var now = now();
        Map<Long, ProductVariant> found = new LinkedHashMap<>();
        Map<Long, List<Promotion>> candidates = new HashMap<>();
        for (var row : variants.findPublicVariantsWithPromotions(
            productId,
            ActiveStatus.ACTIVE,
            now
        )) {
            var variant = row.getVariant();
            found.putIfAbsent(variant.getVariantId(), variant);
            if (row.getProductPromotion() != null) {
                candidates
                    .computeIfAbsent(variant.getVariantId(), ignored ->
                        new ArrayList<>()
                    )
                    .add(row.getProductPromotion());
            }
            if (row.getVariantPromotion() != null) {
                candidates
                    .computeIfAbsent(variant.getVariantId(), ignored ->
                        new ArrayList<>()
                    )
                    .add(row.getVariantPromotion());
            }
            var categoryPromotion = row.getCategoryPromotion();
            if (categoryPromotion != null &&
                categoryPromotion.categoryDiscount(variant.getProduct().getCategory()) != null) {
                candidates.computeIfAbsent(variant.getVariantId(), ignored -> new ArrayList<>())
                    .add(categoryPromotion);
            }
        }
        return found
            .values()
            .stream()
            .map(variant ->
                response(
                    variant,
                    bestPrice(
                        variant.getPrice(),
                        candidates.getOrDefault(
                            variant.getVariantId(),
                            List.of()
                        ),
                        now,
                        variant.getProduct().getCategory()
                    )
                )
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public ProductVariantResponse variantResponse(ProductVariant variant) {
        return response(
            variant,
            priceVariants(List.of(variant), now()).get(variant.getVariantId())
        );
    }

    public PriceCalculation bestPrice(
        BigDecimal base,
        Collection<Promotion> promotions,
        LocalDateTime now
    ) {
        return bestPrice(base, promotions, now, null);
    }

    private PriceCalculation bestPrice(
        BigDecimal base,
        Collection<Promotion> promotions,
        LocalDateTime now,
        Category category
    ) {
        BigDecimal bestDiscount = BigDecimal.ZERO.setScale(2);
        BigDecimal bestPercent = null;
        Promotion best = null;
        for (var promotion : promotions) {
            BigDecimal discountPercent = promotion.discountPercentFor(category);
            if (
                !active(
                    promotion.getStatus(),
                    promotion.getStartDate(),
                    promotion.getEndDate(),
                    now
                ) ||
                discountPercent.signum() <= 0 ||
                discountPercent.compareTo(HUNDRED) > 0
            ) continue;
            BigDecimal discount = percent(
                base,
                discountPercent
            ).min(base);
            int comparison = discount.compareTo(bestDiscount);
            if (
                discount.signum() > 0 &&
                (comparison > 0 ||
                    (comparison == 0 &&
                        (best == null ||
                            promotion.getPromotionId() <
                                best.getPromotionId())))
            ) {
                bestDiscount = discount;
                bestPercent = discountPercent;
                best = promotion;
            }
        }
        return new PriceCalculation(
            base,
            base.subtract(bestDiscount),
            bestDiscount,
            best == null ? null : MarketingMapper.info(best, bestPercent)
        );
    }

    public BigDecimal voucherDiscount(
        Voucher voucher,
        BigDecimal amount,
        LocalDateTime now
    ) {
        if (
            !active(
                voucher.getStatus(),
                voucher.getStartDate(),
                voucher.getEndDate(),
                now
            ) ||
            voucher.getQuantity() <= 0 ||
            amount.compareTo(voucher.getMinOrderAmount()) < 0 ||
            voucher.getDiscountValue().signum() <= 0 ||
            (voucher.getDiscountType() == DiscountType.PERCENT &&
                voucher.getDiscountValue().compareTo(HUNDRED) > 0)
        ) {
            throw new BadRequestException(
                "Voucher không hợp lệ hoặc không đủ điều kiện sử dụng"
            );
        }
        BigDecimal discount =
            voucher.getDiscountType() == DiscountType.PERCENT
                ? percent(amount, voucher.getDiscountValue())
                : voucher.getDiscountValue();
        if (voucher.getMaxDiscountAmount() != null) discount = discount.min(
            voucher.getMaxDiscountAmount()
        );
        return discount
            .min(amount)
            .max(BigDecimal.ZERO)
            .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return checkedAmount(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public BigDecimal checkedAmount(BigDecimal amount) {
        if (
            amount.signum() < 0 ||
            amount.scale() > 2 ||
            amount.compareTo(MAX_AMOUNT) > 0
        ) {
            throw new BadRequestException(
                "Số tiền vượt giới hạn DECIMAL(14,2)"
            );
        }
        return amount;
    }

    private static BigDecimal percent(BigDecimal amount, BigDecimal percent) {
        return amount
            .multiply(percent)
            .divide(HUNDRED)
            .setScale(2, RoundingMode.HALF_UP);
    }

    private static boolean active(
        ActiveStatus status,
        LocalDateTime start,
        LocalDateTime end,
        LocalDateTime now
    ) {
        return (
            status == ActiveStatus.ACTIVE &&
            !start.isAfter(now) &&
            !end.isBefore(now)
        );
    }

    private ProductVariantResponse response(
        ProductVariant variant,
        PriceCalculation price
    ) {
        return new ProductVariantResponse(
            variant.getVariantId(),
            variant.getProduct().getProductId(),
            variant.getSku(),
            CatalogMapper.size(variant.getSize()),
            CatalogMapper.color(variant.getColor()),
            variant.getPrice(),
            variant.getQuantity(),
            variant.getStatus(),
            price.effectivePrice(),
            price.promotion()
        );
    }
}
