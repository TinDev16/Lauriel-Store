package com.lauriel.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lauriel.store.dto.response.PageResponse;
import com.lauriel.store.dto.response.ProductSummaryResponse;
import com.lauriel.store.repository.ProductImageRepository;
import com.lauriel.store.repository.ProductRepository;
import com.lauriel.store.repository.ProductVariantRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

class ProductSearchCacheTest {

    @Test
    @SuppressWarnings("unchecked")
    void reusesInMemoryCacheOnRepeatedSearchAndEvictsOnClear() {
        ProductRepository productRepo = mock(ProductRepository.class);
        CategoryService categoryService = mock(CategoryService.class);
        PricingService pricingService = mock(PricingService.class);
        ProductImageRepository imageRepo = mock(ProductImageRepository.class);
        ProductVariantRepository variantRepo = mock(ProductVariantRepository.class);
        ProductSearchCache cache = new ProductSearchCache();

        ProductService service = new ProductService(
            productRepo,
            categoryService,
            pricingService,
            imageRepo,
            variantRepo,
            cache
        );

        when(productRepo.findBy(any(Specification.class), any(Function.class)))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 12), 0));
        when(pricingService.priceProducts(any(), any())).thenReturn(Map.of());

        PageResponse<ProductSummaryResponse> first = service.listPublic(
            0, 12, "Áo Polo", null, null, null, null, null, "createdAt", "desc"
        );
        PageResponse<ProductSummaryResponse> second = service.listPublic(
            0, 12, "  áo polo  ", null, null, null, null, null, "createdAt", "desc"
        );

        assertThat(first).isSameAs(second);
        assertThat(cache.size()).isEqualTo(1);
        verify(productRepo, times(1)).findBy(any(Specification.class), any(Function.class));

        // Different price filter triggers a new DB query and new cache entry
        service.listPublic(
            0, 12, "Áo Polo", null, null, null, BigDecimal.valueOf(100000), null, "createdAt", "desc"
        );
        assertThat(cache.size()).isEqualTo(2);
        verify(productRepo, times(2)).findBy(any(Specification.class), any(Function.class));

        // Eviction clears cache so next search queries DB again
        cache.evictAll();
        assertThat(cache.size()).isZero();
        service.listPublic(
            0, 12, "Áo Polo", null, null, null, null, null, "createdAt", "desc"
        );
        verify(productRepo, times(3)).findBy(any(Specification.class), any(Function.class));
    }
}
