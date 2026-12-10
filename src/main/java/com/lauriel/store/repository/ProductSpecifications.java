package com.lauriel.store.repository;

import com.lauriel.store.entity.Product;
import com.lauriel.store.entity.ProductVariant;
import com.lauriel.store.entity.enums.ActiveStatus;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {

    private ProductSpecifications() {}

    public static Specification<Product> activeCatalog(
        String keyword,
        Long categoryId,
        Long sizeId,
        Long colorId
    ) {
        return activeCatalog(keyword, categoryId, sizeId, colorId, null, null);
    }

    public static Specification<Product> activeCatalog(
        String keyword,
        Long categoryId,
        Long sizeId,
        Long colorId,
        BigDecimal minPrice,
        BigDecimal maxPrice
    ) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(
                builder.equal(root.get("status"), ActiveStatus.ACTIVE)
            );
            predicates.add(
                builder.equal(
                    root.get("category").get("status"),
                    ActiveStatus.ACTIVE
                )
            );
            if (categoryId != null) {
                predicates.add(
                    builder.equal(
                        root.get("category").get("categoryId"),
                        categoryId
                    )
                );
            }
            if (keyword != null && !keyword.isBlank()) {
                String literal = keyword
                    .strip()
                    .toLowerCase(Locale.ROOT)
                    .replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_");
                String pattern = "%" + literal + "%";
                var nameMatch = builder.like(
                    builder.lower(root.get("productName")),
                    pattern,
                    '!'
                );
                var categoryMatch = builder.like(
                    builder.lower(root.get("category").get("categoryName")),
                    pattern,
                    '!'
                );
                var descriptionExpr = builder.lower(root.get("description"));
                var descriptionMatch = literal.length() <= 3
                    ? builder.like(
                        builder.concat(
                            builder.literal(" "),
                            builder.concat(descriptionExpr, builder.literal(" "))
                        ),
                        "% " + literal + "%",
                        '!'
                    )
                    : builder.like(descriptionExpr, pattern, '!');
                predicates.add(
                    builder.or(nameMatch, categoryMatch, descriptionMatch)
                );
            }
            if (minPrice != null) {
                predicates.add(
                    builder.greaterThanOrEqualTo(root.get("price"), minPrice)
                );
            }
            if (maxPrice != null) {
                predicates.add(
                    builder.lessThanOrEqualTo(root.get("price"), maxPrice)
                );
            }
            if (sizeId != null || colorId != null) {
                var variants = query.subquery(Long.class);
                var variant = variants.from(ProductVariant.class);
                List<Predicate> matches = new ArrayList<>();
                matches.add(builder.equal(variant.get("product"), root));
                matches.add(
                    builder.equal(variant.get("status"), ActiveStatus.ACTIVE)
                );
                if (sizeId != null) matches.add(
                    builder.equal(variant.get("size").get("sizeId"), sizeId)
                );
                if (colorId != null) matches.add(
                    builder.equal(variant.get("color").get("colorId"), colorId)
                );
                variants
                    .select(variant.get("variantId"))
                    .where(matches.toArray(Predicate[]::new));
                predicates.add(builder.exists(variants));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
