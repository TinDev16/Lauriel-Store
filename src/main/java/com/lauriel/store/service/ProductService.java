package com.lauriel.store.service;

import com.lauriel.store.dto.request.ProductRequest;
import com.lauriel.store.dto.response.*;
import com.lauriel.store.entity.Category;
import com.lauriel.store.entity.Product;
import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.exception.BadRequestException;
import com.lauriel.store.exception.ResourceNotFoundException;
import com.lauriel.store.mapper.CatalogMapper;
import com.lauriel.store.repository.ProductImageRepository;
import com.lauriel.store.repository.ProductRepository;
import com.lauriel.store.repository.ProductSpecifications;
import com.lauriel.store.repository.ProductSummaryView;
import com.lauriel.store.repository.ProductVariantRepository;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Set<String> SORT_FIELDS = Set.of(
        "price",
        "productName",
        "createdAt"
    );
    private final ProductRepository productRepository;
    private final CategoryService categories;
    private final PricingService pricing;
    private final ProductImageRepository productImages;
    private final ProductVariantRepository productVariants;
    private final ProductSearchCache searchCache;

    public ProductService(
        ProductRepository productRepository,
        CategoryService categories,
        PricingService pricing,
        ProductImageRepository productImages
    ) {
        this(productRepository, categories, pricing, productImages, null, null);
    }

    public ProductService(
        ProductRepository productRepository,
        CategoryService categories,
        PricingService pricing,
        ProductImageRepository productImages,
        ProductVariantRepository productVariants
    ) {
        this(productRepository, categories, pricing, productImages, productVariants, null);
    }

    @Autowired
    public ProductService(
        ProductRepository productRepository,
        CategoryService categories,
        PricingService pricing,
        ProductImageRepository productImages,
        ProductVariantRepository productVariants,
        ProductSearchCache searchCache
    ) {
        this.productRepository = productRepository;
        this.categories = categories;
        this.pricing = pricing;
        this.productImages = productImages;
        this.productVariants = productVariants;
        this.searchCache = searchCache;
    }

    private void evictSearchCache() {
        if (searchCache != null) {
            searchCache.evictAll();
        }
    }

    private Map<Long, Long> stockTotals(Collection<Long> productIds) {
        if (productVariants == null || productIds == null || productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        var map = new HashMap<Long, Long>();
        productVariants.countForProducts(productIds).forEach(item ->
            map.put(item.getProductId(), item.getTotalQuantity())
        );
        return map;
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long productId) {
        return CatalogMapper.product(requireProduct(productId));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> listPublic(
        int page,
        int size,
        String keyword,
        Long categoryId,
        Long sizeId,
        Long colorId,
        String sortBy,
        String direction
    ) {
        return listPublic(
            page,
            size,
            keyword,
            categoryId,
            sizeId,
            colorId,
            null,
            null,
            sortBy,
            direction
        );
    }

    @Transactional(readOnly = true)
    public java.math.BigDecimal maxPublicPrice() {
        var max = productRepository.findMaxActiveProductPrice();
        if (max == null || max.signum() <= 0) {
            return java.math.BigDecimal.valueOf(2000000);
        }
        long rounded = ((max.longValue() + 49999L) / 50000L) * 50000L;
        return java.math.BigDecimal.valueOf(Math.max(rounded, 500000L));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> listPublic(
        int page,
        int size,
        String keyword,
        Long categoryId,
        Long sizeId,
        Long colorId,
        java.math.BigDecimal minPrice,
        java.math.BigDecimal maxPrice,
        String sortBy,
        String direction
    ) {
        validateList(page, size, categoryId, sizeId, colorId, sortBy);
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            var tmp = minPrice;
            minPrice = maxPrice;
            maxPrice = tmp;
        }
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("direction chỉ hỗ trợ asc hoặc desc");
        }
        ProductSearchCache.SearchKey cacheKey = searchCache == null
            ? null
            : ProductSearchCache.SearchKey.of(
                page,
                size,
                keyword,
                categoryId,
                sizeId,
                colorId,
                minPrice,
                maxPrice,
                sortBy,
                sortDirection.name()
            );
        if (cacheKey != null) {
            var cached = searchCache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
        }
        var pageable = PageRequest.of(
            page,
            size,
            Sort.by(sortDirection, sortBy).and(Sort.by("productId"))
        );
        var result = productRepository.findBy(
            ProductSpecifications.activeCatalog(
                keyword,
                categoryId,
                sizeId,
                colorId,
                minPrice,
                maxPrice
            ),
            query -> query.as(ProductSummaryView.class).page(pageable)
        );
        var basePrices = result
            .getContent()
            .stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    ProductSummaryView::getProductId,
                    ProductSummaryView::getPrice
                )
            );
        var prices = pricing.priceProducts(basePrices, pricing.now());
        var productIds = result
            .getContent()
            .stream()
            .map(ProductSummaryView::getProductId)
            .toList();
        var stockMap = stockTotals(productIds);
        var content = result
            .getContent()
            .stream()
            .map(product ->
                summary(
                    product,
                    prices.get(product.getProductId()),
                    stockMap.getOrDefault(product.getProductId(), 0L)
                )
            )
            .toList();
        var response = new PageResponse<>(
            content,
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalPages()
        );
        if (cacheKey != null) {
            searchCache.put(cacheKey, response);
        }
        return response;
    }

    @Transactional(readOnly = true)
    public java.util.List<ProductSummaryResponse> featured(int limit) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit phải từ 1 đến 100");
        }
        var featured = productRepository.findFeaturedProducts(
            PageRequest.of(0, limit)
        );
        var basePrices = featured
            .stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    Product::getProductId,
                    Product::getPrice
                )
            );
        var prices = pricing.priceProducts(basePrices, pricing.now());
        var productIds = featured
            .stream()
            .map(Product::getProductId)
            .toList();
        var stockMap = stockTotals(productIds);
        return featured
            .stream()
            .map(product ->
                summary(
                    product,
                    prices.get(product.getProductId()),
                    stockMap.getOrDefault(product.getProductId(), 0L)
                )
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public java.util.List<ProductSummaryResponse> listByIds(java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        var limitedIds = ids.stream().filter(java.util.Objects::nonNull).distinct().limit(12).toList();
        if (limitedIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        var found = productRepository.findByProductIdInAndStatusAndCategory_Status(
            limitedIds,
            ActiveStatus.ACTIVE,
            ActiveStatus.ACTIVE
        );
        var basePrices = found
            .stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    Product::getProductId,
                    Product::getPrice
                )
            );
        var prices = pricing.priceProducts(basePrices, pricing.now());
        var stockMap = stockTotals(limitedIds);
        var productMap = found
            .stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    Product::getProductId,
                    product -> summary(
                        product,
                        prices.get(product.getProductId()),
                        stockMap.getOrDefault(product.getProductId(), 0L)
                    )
                )
            );
        return limitedIds
            .stream()
            .map(productMap::get)
            .filter(java.util.Objects::nonNull)
            .toList();
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getPublicDetail(Long productId) {
        var product = productRepository
            .findByProductIdAndStatusAndCategory_Status(
                productId,
                ActiveStatus.ACTIVE,
                ActiveStatus.ACTIVE
            )
            .orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm")
            );
        var variants = pricing.publicVariants(productId);
        var images = productImages
            .findByProduct_ProductIdOrderByDisplayOrderAscProductImageIdAsc(
                productId
            )
            .stream()
            .map(i ->
                new ProductImageResponse(
                    i.getProductImageId(),
                    i.getImageUrl(),
                    i.isPrimary(),
                    i.getDisplayOrder(),
                    i.getColor() == null ? null : i.getColor().getColorId(),
                    i.getColor() == null ? null : i.getColor().getColorName()
                )
            )
            .toList();
        return new ProductDetailResponse(
            product.getProductId(),
            product.getProductName(),
            CatalogMapper.category(product.getCategory()),
            product.getDescription(),
            product.getPrice(),
            product.getImgUrl(),
            product.getStatus(),
            variants,
            images
        );
    }

    @Transactional(readOnly = true)
    public java.util.List<ProductSummaryResponse> related(
        Long productId,
        int limit
    ) {
        if (limit < 1 || limit > 10) throw new BadRequestException(
            "limit phải từ 1 đến 10"
        );
        var current = productRepository
            .findByProductIdAndStatusAndCategory_Status(
                productId,
                ActiveStatus.ACTIVE,
                ActiveStatus.ACTIVE
            )
            .orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm")
            );
        var related = productRepository.findRelated(
            productId,
            current.getCategory().getCategoryId(),
            ActiveStatus.ACTIVE,
            PageRequest.of(0, limit)
        );
        var basePrices = related
            .stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    Product::getProductId,
                    Product::getPrice
                )
            );
        var prices = pricing.priceProducts(basePrices, pricing.now());
        var productIds = related
            .stream()
            .map(Product::getProductId)
            .toList();
        var stockMap = stockTotals(productIds);
        return related
            .stream()
            .map(product -> {
                var price = prices.get(product.getProductId());
                return summary(
                    product,
                    price,
                    stockMap.getOrDefault(product.getProductId(), 0L)
                );
            })
            .toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        apply(
            product,
            request,
            categories.requireAssignable(request.categoryId())
        );
        var saved = CatalogMapper.product(productRepository.saveAndFlush(product));
        evictSearchCache();
        return saved;
    }

    @Transactional
    public ProductResponse update(Long productId, ProductRequest request) {
        Product product = requireProduct(productId);
        Category category;
        if (
            product.getCategory().getCategoryId().equals(request.categoryId())
        ) {
            category = product.getCategory();
        } else {
            category = categories.requireAssignable(request.categoryId());
        }
        apply(product, request, category);
        var saved = CatalogMapper.product(productRepository.saveAndFlush(product));
        evictSearchCache();
        return saved;
    }

    @Transactional
    public ProductResponse updateStatus(Long productId, ActiveStatus status) {
        var product = requireProduct(productId);
        product.setStatus(status);
        var saved = CatalogMapper.product(productRepository.saveAndFlush(product));
        evictSearchCache();
        return saved;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> listAdmin(
        int page,
        int size,
        String keyword,
        Long categoryId,
        ActiveStatus status
    ) {
        var filter = adminFilter(keyword, categoryId, status);
        var pageable = InventoryPagination.page(
            page,
            size,
            Sort.by(Sort.Order.asc("status"), Sort.Order.desc("productId"))
        );
        var result = productRepository.findBy(filter, query ->
            query.as(ProductSummaryView.class).page(pageable)
        );
        var content = result.getContent().stream().map(this::summary).toList();
        return new PageResponse<>(
            content,
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public long countByStatus(ActiveStatus status) {
        if (status == null) {
            return productRepository.count();
        }
        return productRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public java.util.List<Product> listAll() {
        return productRepository.findAll(
            Sort.by(Sort.Order.asc("productName"), Sort.Order.asc("productId"))
        );
    }

    @Transactional(readOnly = true)
    public java.util.List<Product> listForExport(
        String keyword,
        Long categoryId,
        ActiveStatus status
    ) {
        var filter = adminFilter(keyword, categoryId, status);
        return productRepository.findAll(
            filter,
            Sort.by(Sort.Order.asc("status"), Sort.Order.desc("productId"))
        );
    }

    public org.springframework.data.jpa.domain.Specification<Product> adminFilter(
        String keyword,
        Long categoryId,
        ActiveStatus status
    ) {
        return (root, query, cb) -> {
            var predicates =
                new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (status != null) predicates.add(
                cb.equal(root.get("status"), status)
            );
            if (categoryId != null) predicates.add(
                cb.equal(root.get("category").get("categoryId"), categoryId)
            );
            if (keyword != null && !keyword.isBlank()) {
                String escaped = keyword
                    .strip()
                    .toLowerCase(java.util.Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
                predicates.add(
                    cb.like(
                        cb.lower(root.get("productName")),
                        "%" + escaped + "%",
                        '\\'
                    )
                );
            }
            return cb.and(
                predicates.toArray(
                    jakarta.persistence.criteria.Predicate[]::new
                )
            );
        };
    }

    private ProductSummaryResponse summary(
        ProductSummaryView product,
        PriceCalculation price,
        Long totalStock
    ) {
        var category = product.getCategory();
        return new ProductSummaryResponse(
            product.getProductId(),
            product.getProductName(),
            new CategorySummaryResponse(
                category.getCategoryId(),
                category.getCategoryName()
            ),
            product.getPrice(),
            product.getImgUrl(),
            product.getStatus(),
            price != null ? price.effectivePrice() : product.getPrice(),
            price != null ? price.promotion() : null,
            totalStock
        );
    }

    private ProductSummaryResponse summary(
        Product product,
        PriceCalculation price,
        Long totalStock
    ) {
        return new ProductSummaryResponse(
            product.getProductId(),
            product.getProductName(),
            CatalogMapper.category(product.getCategory()),
            product.getPrice(),
            product.getImgUrl(),
            product.getStatus(),
            price != null ? price.effectivePrice() : product.getPrice(),
            price != null ? price.promotion() : null,
            totalStock
        );
    }

    private ProductSummaryResponse summary(
        ProductSummaryView product,
        PriceCalculation price
    ) {
        return summary(product, price, null);
    }

    private ProductSummaryResponse summary(
        Product product,
        PriceCalculation price
    ) {
        return summary(product, price, null);
    }

    private ProductSummaryResponse summary(ProductSummaryView product) {
        var category = product.getCategory();
        return new ProductSummaryResponse(
            product.getProductId(),
            product.getProductName(),
            new CategorySummaryResponse(
                category.getCategoryId(),
                category.getCategoryName()
            ),
            product.getPrice(),
            product.getImgUrl(),
            product.getStatus()
        );
    }

    private void validateList(
        int page,
        int size,
        Long categoryId,
        Long sizeId,
        Long colorId,
        String sortBy
    ) {
        if (
            page < 0 ||
            size < 1 ||
            size > 100 ||
            (long) page * size > Integer.MAX_VALUE
        ) {
            throw new BadRequestException(
                "Phân trang không hợp lệ; size phải từ 1 đến 100"
            );
        }
        if (
            (categoryId != null && categoryId <= 0) ||
            (sizeId != null && sizeId <= 0) ||
            (colorId != null && colorId <= 0)
        ) {
            throw new BadRequestException(
                "categoryId/sizeId/colorId phải là số dương"
            );
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException(
                "sortBy chỉ hỗ trợ price, productName, createdAt"
            );
        }
    }

    private Product requireProduct(Long productId) {
        return productRepository
            .findById(productId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy sản phẩm")
            );
    }

    private void apply(
        Product product,
        ProductRequest request,
        Category category
    ) {
        product.setCategory(category);
        product.setProductName(request.productName().strip());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImgUrl(request.imgUrl());
        product.setStatus(request.status());
    }
}
