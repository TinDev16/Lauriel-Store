package com.lauriel.store.repository;

import com.lauriel.store.entity.ProductVariant;
import com.lauriel.store.entity.enums.ActiveStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ProductVariantRepository
    extends
        JpaRepository<ProductVariant, Long>,
        JpaSpecificationExecutor<ProductVariant>
{
    @Query("select count(distinct v.product.productId) from ProductVariant v where v.quantity <= :quantity")
    long countDistinctProductByQuantityLessThanEqual(int quantity);

    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findByProduct_ProductIdOrderByColor_ColorNameAscSize_SizeNameAscVariantIdAsc(
        Long productId
    );

    long countByQuantityLessThanEqual(int quantity);

    @Query(
        "select v.product.productId as productId, count(v) as variants, " +
            "coalesce(sum(v.quantity), 0) as totalQuantity from ProductVariant v " +
            "where v.product.productId in :ids group by v.product.productId"
    )
    List<VariantCount> countForProducts(java.util.Collection<Long> ids);

    interface VariantCount {
        Long getProductId();
        long getVariants();
        long getTotalQuantity();
    }

    @EntityGraph(attributePaths = { "product", "size", "color" })
    org.springframework.data.domain.Page<ProductVariant> findByProduct_ProductId(
        Long productId,
        org.springframework.data.domain.Pageable pageable
    );

    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findByProduct_ProductIdAndStatusOrderByVariantIdAsc(
        Long productId,
        ActiveStatus status
    );

    @Override
    @EntityGraph(attributePaths = { "product", "size", "color" })
    Optional<ProductVariant> findById(Long variantId);

    @Override
    @EntityGraph(attributePaths = { "product", "size", "color" })
    Page<ProductVariant> findAll(
        Specification<ProductVariant> specification,
        Pageable pageable
    );

    @Override
    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findAll(
        Specification<ProductVariant> specification,
        org.springframework.data.domain.Sort sort
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ProductVariant v where v.variantId = :variantId")
    Optional<ProductVariant> findByIdForUpdate(Long variantId);

    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findByVariantIdIn(
        java.util.Collection<Long> variantIds
    );

    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findByProduct_ProductIdInOrderByProduct_ProductIdAscVariantIdAsc(
        java.util.Collection<Long> productIds
    );

    @Query(
        "select v from ProductVariant v join fetch v.product join fetch v.size join fetch v.color " +
            "order by v.product.productName, v.size.sizeName, v.color.colorName, v.variantId"
    )
    List<ProductVariant> findAllForSelection();

    @Query(
        "select v as variant, productPromotion as productPromotion, variantPromotion as variantPromotion, " +
            "categoryPromotion as categoryPromotion " +
            "from ProductVariant v join fetch v.product product left join fetch product.category " +
            "join fetch v.size join fetch v.color " +
            "left join PromotionProduct pp on pp.product = v.product " +
            "left join pp.promotion productPromotion on productPromotion.status=:status " +
            "and productPromotion.startDate<=:now and productPromotion.endDate>=:now " +
            "and not exists (select scoped.id.variantId from PromotionVariant scoped " +
            "where scoped.promotion=productPromotion and scoped.variant.product=v.product) " +
            "left join PromotionVariant pv on pv.variant=v " +
            "left join pv.promotion variantPromotion on variantPromotion.status=:status " +
            "and variantPromotion.startDate<=:now and variantPromotion.endDate>=:now " +
            "left join Promotion categoryPromotion on categoryPromotion.categoryRates is not null " +
            "and categoryPromotion.status=:status and categoryPromotion.startDate<=:now " +
            "and categoryPromotion.endDate>=:now " +
            "and not exists (select scoped.id.variantId from PromotionVariant scoped " +
            "where scoped.promotion=categoryPromotion and scoped.variant.product=v.product) " +
            "where v.product.productId=:productId and v.status=:status " +
            "order by v.variantId, productPromotion.promotionId, variantPromotion.promotionId"
    )
    List<VariantPromotionView> findPublicVariantsWithPromotions(
        Long productId,
        ActiveStatus status,
        java.time.LocalDateTime now
    );

    @Query(
        "select v.size.sizeId as sizeId, v.color.colorId as colorId " +
            "from ProductVariant v where v.product.productId = :productId"
    )
    List<VariantAttributes> findAttributesByProductId(Long productId);

    interface VariantAttributes {
        Long getSizeId();
        Long getColorId();
    }

    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCaseAndVariantIdNot(String sku, Long variantId);
    boolean existsByProduct_ProductIdAndSize_SizeIdAndColor_ColorId(
        Long productId,
        Long sizeId,
        Long colorId
    );
    boolean existsByProduct_ProductIdAndSize_SizeIdAndColor_ColorIdAndVariantIdNot(
        Long productId,
        Long sizeId,
        Long colorId,
        Long variantId
    );

    @EntityGraph(attributePaths = { "product", "size", "color" })
    List<ProductVariant> findByProduct_ProductIdInAndStatusOrderByVariantIdAsc(
        java.util.Collection<Long> productIds,
        ActiveStatus status
    );
}
