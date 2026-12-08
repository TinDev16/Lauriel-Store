package com.lauriel.store.service;

import com.lauriel.store.dto.response.PageResponse;
import com.lauriel.store.dto.response.ProductSummaryResponse;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductSearchCache {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchCache.class);
    private static final int MAX_ENTRIES = 150;
    private static final long TTL_MILLIS = 60_000L;

    public record SearchKey(
        int page,
        int size,
        String keyword,
        Long categoryId,
        Long sizeId,
        Long colorId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String sortBy,
        String direction
    ) {
        public static SearchKey of(
            int page,
            int size,
            String keyword,
            Long categoryId,
            Long sizeId,
            Long colorId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortBy,
            String direction
        ) {
            String normalizedKeyword = (keyword == null || keyword.isBlank())
                ? null
                : keyword.strip().toLowerCase(Locale.ROOT);
            BigDecimal normMin = normalizeAmount(minPrice);
            BigDecimal normMax = normalizeAmount(maxPrice);
            String normSort = sortBy == null ? "createdAt" : sortBy.strip();
            String normDir = direction == null ? "desc" : direction.strip().toLowerCase(Locale.ROOT);
            return new SearchKey(
                page,
                size,
                normalizedKeyword,
                categoryId,
                sizeId,
                colorId,
                normMin,
                normMax,
                normSort,
                normDir
            );
        }

        private static BigDecimal normalizeAmount(BigDecimal value) {
            if (value == null) return null;
            BigDecimal stripped = value.stripTrailingZeros();
            return stripped.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : stripped;
        }
    }

    private record CacheEntry(PageResponse<ProductSummaryResponse> value, long createdAt) {}

    private final Map<SearchKey, CacheEntry> entries = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<SearchKey, CacheEntry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    public synchronized PageResponse<ProductSummaryResponse> get(SearchKey key) {
        CacheEntry entry = entries.get(key);
        if (entry == null) {
            log.debug("SEARCH CACHE MISS: {}", key);
            return null;
        }
        if (System.currentTimeMillis() - entry.createdAt() > TTL_MILLIS) {
            entries.remove(key);
            log.debug("SEARCH CACHE EXPIRED: {}", key);
            return null;
        }
        log.info("SEARCH CACHE HIT (reused in-memory result): keyword='{}', page={}, size={}", key.keyword(), key.page(), key.size());
        return entry.value();
    }

    public synchronized void put(SearchKey key, PageResponse<ProductSummaryResponse> value) {
        if (key == null || value == null) return;
        entries.put(key, new CacheEntry(value, System.currentTimeMillis()));
    }

    public synchronized void evictAll() {
        if (!entries.isEmpty()) {
            log.info("SEARCH CACHE EVICTED ({} entries cleared)", entries.size());
            entries.clear();
        }
    }

    public synchronized int size() {
        return entries.size();
    }
}
