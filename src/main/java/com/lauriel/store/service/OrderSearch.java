package com.lauriel.store.service;

import com.lauriel.store.entity.Order;
import com.lauriel.store.entity.enums.OrderStatus;
import com.lauriel.store.exception.BadRequestException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

final class OrderSearch {

    private static final int MAX_RULES = 10;

    private OrderSearch() {}

    static Specification<Order> specification(String[] rules) {
        if (rules == null || rules.length == 0) return (root, query, builder) -> null;
        if (rules.length > MAX_RULES) throw invalid();
        var conditions = Arrays.stream(rules).map(OrderSearch::parse).toList();
        return (root, query, builder) -> {
            Predicate result = conditions.getFirst().predicate(root, builder);
            for (var condition : conditions.subList(1, conditions.size())) {
                Predicate next = condition.predicate(root, builder);
                result = condition.join() == Join.OR
                    ? builder.or(result, next)
                    : builder.and(result, next);
            }
            return result;
        };
    }

    private static Condition parse(String rule) {
        String[] parts = rule.split("\\|", 4);
        if (parts.length != 4 || parts[3].isBlank() || parts[3].length() > 100) throw invalid();
        try {
            Join join = Join.valueOf(parts[0]);
            Field field = Field.valueOf(parts[1]);
            Operator operator = Operator.valueOf(parts[2]);
            String value = parts[3].strip();
            if ((field == Field.PROVINCE || field == Field.STATUS) && operator != Operator.EQ) throw invalid();
            return switch (field) {
                case PROVINCE -> new Condition(join, (root, builder) ->
                    builder.equal(builder.lower(root.get("shippingProvince")), normalizeProvince(value).toLowerCase(Locale.ROOT)));
                case STATUS -> {
                    OrderStatus status = OrderStatus.valueOf(value);
                    yield new Condition(join, (root, builder) -> builder.equal(root.get("status"), status));
                }
                case AMOUNT -> {
                    if (!value.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) throw invalid();
                    BigDecimal amount = new BigDecimal(value);
                    yield new Condition(join, (root, builder) -> compare(builder, root.get("finalAmount"), operator, amount));
                }
                case DATE -> {
                    var start = LocalDate.parse(value).atStartOfDay();
                    var end = start.plusDays(1);
                    yield new Condition(join, (root, builder) -> switch (operator) {
                        case EQ -> builder.and(builder.greaterThanOrEqualTo(root.get("createdAt"), start),
                            builder.lessThan(root.get("createdAt"), end));
                        case LT -> builder.lessThan(root.get("createdAt"), start);
                        case GT -> builder.greaterThanOrEqualTo(root.get("createdAt"), end);
                    });
                }
            };
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            throw invalid();
        }
    }

    private static <T extends Comparable<? super T>> Predicate compare(
        CriteriaBuilder builder, Expression<T> column, Operator operator, T value
    ) {
        return switch (operator) {
            case EQ -> builder.equal(column, value);
            case LT -> builder.lessThan(column, value);
            case GT -> builder.greaterThan(column, value);
        };
    }

    static String normalizeProvince(String province) {
        if (province == null || province.isBlank()) return null;
        String value = province.strip().replaceAll("\\s+", " ");
        String alias = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("[^a-z]", "");
        return switch (alias) {
            case "hn", "hanoi", "tphanoi", "thanhphohanoi" -> "Hà Nội";
            case "hcm", "tphcm", "hochiminh", "tphochiminh", "thanhphohochiminh" -> "Thành phố Hồ Chí Minh";
            default -> value;
        };
    }

    private static BadRequestException invalid() {
        return new BadRequestException("Điều kiện tìm kiếm nâng cao không hợp lệ.");
    }

    private enum Join { AND, OR }
    private enum Field { PROVINCE, STATUS, AMOUNT, DATE }
    private enum Operator { EQ, LT, GT }

    @FunctionalInterface
    private interface Criterion {
        Predicate predicate(Root<Order> root, CriteriaBuilder builder);
    }

    private record Condition(Join join, Criterion criterion) {
        Predicate predicate(Root<Order> root, CriteriaBuilder builder) {
            return criterion.predicate(root, builder);
        }
    }
}
