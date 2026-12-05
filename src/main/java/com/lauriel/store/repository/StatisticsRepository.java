package com.lauriel.store.repository;

import com.lauriel.store.dto.statistics.StatisticsReport;
import com.lauriel.store.entity.enums.OrderStatus;
import com.lauriel.store.entity.enums.SalesChannel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StatisticsRepository {

    public record OrderAggregate(
        long total,
        long delivered,
        long cancelled,
        BigDecimal revenue,
        BigDecimal voucherDiscount,
        long voucherOrders,
        BigDecimal orderPromotionDiscount,
        long orderPromotionOrders
    ) {}

    public record DailyRevenue(
        LocalDate date,
        BigDecimal revenue,
        long orders
    ) {}

    public record DailyCustomers(LocalDate date, long count) {}

    public record ChannelAggregate(
        SalesChannel channel,
        long buyers,
        long orders,
        long delivered,
        long cancelled,
        BigDecimal revenue
    ) {}

    public record DailyPurchase(
        LocalDate date,
        long receipts,
        BigDecimal amount,
        long quantity
    ) {}

    public record PromotionAggregate(BigDecimal discount, long quantity) {}

    private final NamedParameterJdbcTemplate jdbc;

    public StatisticsRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static MapSqlParameterSource range(
        LocalDateTime from,
        LocalDateTime until
    ) {
        return new MapSqlParameterSource()
            .addValue("from", from)
            .addValue("until", until);
    }

    private static BigDecimal money(ResultSet rs, String column)
        throws SQLException {
        BigDecimal value = rs.getBigDecimal(column);
        return value == null ? BigDecimal.ZERO : value;
    }

    public OrderAggregate orders(LocalDateTime from, LocalDateTime until) {
        String sql = """
        SELECT COUNT(*) total,
          COALESCE(SUM(CASE WHEN status='DELIVERED' THEN 1 ELSE 0 END),0) delivered,
          COALESCE(SUM(CASE WHEN status='CANCELLED' THEN 1 ELSE 0 END),0) cancelled,
          COALESCE(SUM(CASE WHEN status='DELIVERED' THEN final_amount ELSE 0 END),0) revenue,
          COALESCE(SUM(CASE WHEN status='DELIVERED' THEN discount_amount ELSE 0 END),0) voucher_discount,
          COALESCE(SUM(CASE WHEN status='DELIVERED' AND discount_amount>0 THEN 1 ELSE 0 END),0) voucher_orders,
          COALESCE(SUM(CASE WHEN status='DELIVERED' THEN order_promotion_discount ELSE 0 END),0) order_promotion_discount,
          COALESCE(SUM(CASE WHEN status='DELIVERED' AND order_promotion_discount>0 THEN 1 ELSE 0 END),0) order_promotion_orders
        FROM orders WHERE created_at >= :from AND created_at < :until
        """;
        return jdbc.queryForObject(sql, range(from, until), (rs, n) ->
            new OrderAggregate(
                rs.getLong("total"),
                rs.getLong("delivered"),
                rs.getLong("cancelled"),
                money(rs, "revenue"),
                money(rs, "voucher_discount"),
                rs.getLong("voucher_orders"),
                money(rs, "order_promotion_discount"),
                rs.getLong("order_promotion_orders")
            )
        );
    }

    public Map<OrderStatus, Long> statuses(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql =
            "SELECT status, COUNT(*) total FROM orders " +
            "WHERE created_at >= :from AND created_at < :until GROUP BY status";
        Map<OrderStatus, Long> result = new EnumMap<>(OrderStatus.class);
        jdbc.query(
            sql,
            range(from, until),
            (RowCallbackHandler) rs ->
                result.put(
                    OrderStatus.valueOf(rs.getString("status")),
                    rs.getLong("total")
                )
        );
        return result;
    }

    public List<DailyRevenue> revenueDaily(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql = """
        SELECT DATE(created_at) bucket_date, SUM(final_amount) revenue, COUNT(*) order_count
        FROM orders WHERE status='DELIVERED' AND created_at >= :from AND created_at < :until
        GROUP BY DATE(created_at) ORDER BY bucket_date
        """;
        return jdbc.query(sql, range(from, until), (rs, n) ->
            new DailyRevenue(
                rs.getDate("bucket_date").toLocalDate(),
                money(rs, "revenue"),
                rs.getLong("order_count")
            )
        );
    }

    public List<StatisticsReport.TopProduct> topProducts(
        LocalDateTime from,
        LocalDateTime until,
        int limit,
        boolean byRevenue
    ) {
        String sql =
            """
            SELECT p.product_id, p.product_name, SUM(d.quantity) quantity, SUM(d.subtotal) revenue
            FROM order_details d JOIN orders o ON o.order_id=d.order_id
              JOIN product_variants v ON v.variant_id=d.variant_id
              JOIN products p ON p.product_id=v.product_id
            WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
            GROUP BY p.product_id, p.product_name
            ORDER BY
            """ +
            (byRevenue
                ? " revenue DESC, quantity DESC"
                : " quantity DESC, revenue DESC") +
            ", p.product_id LIMIT :limit";
        var params = range(from, until).addValue("limit", limit);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.TopProduct(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getLong("quantity"),
                money(rs, "revenue")
            )
        );
    }

    public List<StatisticsReport.TopVariant> topVariants(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
        SELECT v.variant_id, v.sku, p.product_name, s.size_name, c.color_name,
               SUM(d.quantity) quantity, SUM(d.subtotal) revenue
        FROM order_details d JOIN orders o ON o.order_id=d.order_id
          JOIN product_variants v ON v.variant_id=d.variant_id
          JOIN products p ON p.product_id=v.product_id
          JOIN sizes s ON s.size_id=v.size_id JOIN colors c ON c.color_id=v.color_id
        WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
        GROUP BY v.variant_id, v.sku, p.product_name, s.size_name, c.color_name
        ORDER BY quantity DESC, revenue DESC, v.variant_id LIMIT :limit
        """;
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.TopVariant(
                    rs.getLong("variant_id"),
                    rs.getString("sku"),
                    rs.getString("product_name"),
                    rs.getString("size_name"),
                    rs.getString("color_name"),
                    rs.getLong("quantity"),
                    money(rs, "revenue")
                )
        );
    }

    public List<StatisticsReport.TopCustomer> topCustomers(
        LocalDateTime from,
        LocalDateTime until,
        int limit,
        boolean byOrders
    ) {
        String sql =
            """
            SELECT c.customer_id, c.customer_name, COUNT(*) order_count, SUM(o.final_amount) spent
            FROM orders o JOIN customers c ON c.customer_id=o.customer_id
            WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
            GROUP BY c.customer_id, c.customer_name
            ORDER BY
            """ +
            (byOrders
                ? " order_count DESC, spent DESC"
                : " spent DESC, order_count DESC") +
            ", c.customer_id LIMIT :limit";
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.TopCustomer(
                    rs.getLong("customer_id"),
                    rs.getString("customer_name"),
                    rs.getLong("order_count"),
                    money(rs, "spent")
                )
        );
    }

    public List<StatisticsReport.CustomerSpendingSummary> customerSpendings(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
            SELECT c.customer_id,
                   c.customer_name,
                   COALESCE(c.phone, u.phone) AS phone,
                   u.email,
                   COUNT(o.order_id) total_orders,
                   COALESCE(SUM(CASE WHEN o.status='DELIVERED' THEN 1 ELSE 0 END), 0) delivered_orders,
                   COALESCE(SUM(CASE WHEN o.status='CANCELLED' THEN 1 ELSE 0 END), 0) cancelled_orders,
                   COALESCE(SUM(CASE WHEN o.status='DELIVERED' THEN o.final_amount ELSE 0 END), 0) total_spent
            FROM customers c
            LEFT JOIN users u ON u.user_id = c.user_id
            JOIN orders o ON c.customer_id = o.customer_id
            WHERE o.created_at >= :from AND o.created_at < :until
            GROUP BY c.customer_id, c.customer_name, COALESCE(c.phone, u.phone), u.email
            ORDER BY total_spent DESC, total_orders DESC, c.customer_id
            LIMIT :limit
            """;
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", Math.max(limit, 50)),
            (rs, n) -> {
                long delivered = rs.getLong("delivered_orders");
                BigDecimal spent = money(rs, "total_spent");
                BigDecimal average = delivered == 0
                    ? BigDecimal.ZERO
                    : spent.divide(BigDecimal.valueOf(delivered), 2, RoundingMode.HALF_UP);
                return new StatisticsReport.CustomerSpendingSummary(
                    rs.getLong("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getLong("total_orders"),
                    delivered,
                    rs.getLong("cancelled_orders"),
                    spent,
                    average
                );
            }
        );
    }

    public long soldQuantity(LocalDateTime from, LocalDateTime until) {
        Long value = jdbc.queryForObject(
            """
            SELECT COALESCE(SUM(d.quantity),0) FROM order_details d
            JOIN orders o ON o.order_id=d.order_id
            WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
            """,
            range(from, until),
            Long.class
        );
        return value == null ? 0 : value;
    }

    public long customersWithOrders(LocalDateTime from, LocalDateTime until) {
        Long value = jdbc.queryForObject(
            """
            SELECT COUNT(DISTINCT customer_id) FROM orders
            WHERE created_at >= :from AND created_at < :until
            """,
            range(from, until),
            Long.class
        );
        return value == null ? 0 : value;
    }

    public StatisticsReport.Inventory inventory(int threshold) {
        String sql = """
        SELECT COALESCE(SUM(quantity),0) stock,
               COALESCE(SUM(CASE WHEN status='ACTIVE' THEN 1 ELSE 0 END),0) active_variants,
               COALESCE(SUM(CASE WHEN quantity>0 AND quantity<=:threshold THEN 1 ELSE 0 END),0) low_stock,
               COALESCE(SUM(CASE WHEN quantity=0 THEN 1 ELSE 0 END),0) out_of_stock,
               COALESCE(SUM(quantity*price),0) selling_value
        FROM product_variants
        """;
        return jdbc.queryForObject(
            sql,
            new MapSqlParameterSource("threshold", threshold),
            (rs, n) ->
                new StatisticsReport.Inventory(
                    rs.getLong("stock"),
                    rs.getLong("active_variants"),
                    rs.getLong("low_stock"),
                    rs.getLong("out_of_stock"),
                    money(rs, "selling_value")
                )
        );
    }

    public List<StatisticsReport.StockVariant> stockVariants(
        int threshold,
        int limit,
        boolean low
    ) {
        String sql =
            """
            SELECT v.variant_id, v.sku, p.product_name, s.size_name, c.color_name, v.quantity
            FROM product_variants v JOIN products p ON p.product_id=v.product_id
              JOIN sizes s ON s.size_id=v.size_id JOIN colors c ON c.color_id=v.color_id
            """ +
            (low ? "WHERE v.quantity > 0 AND v.quantity <= :threshold " : "") +
            "ORDER BY v.quantity " +
            (low ? "ASC" : "DESC") +
            ", v.variant_id LIMIT :limit";
        var params = new MapSqlParameterSource()
            .addValue("threshold", threshold)
            .addValue("limit", limit);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.StockVariant(
                rs.getLong("variant_id"),
                rs.getString("sku"),
                rs.getString("product_name"),
                rs.getString("size_name"),
                rs.getString("color_name"),
                rs.getLong("quantity")
            )
        );
    }

    public StatisticsReport.Purchase purchases(
        LocalDateTime from,
        LocalDateTime until
    ) {
        var params = range(from, until);
        String sql = """
        SELECT COUNT(*) receipts, COALESCE(SUM(total_amount),0) amount
        FROM purchase_receipts
        WHERE status='COMPLETED' AND created_at >= :from AND created_at < :until
        """;
        long[] count = new long[1];
        BigDecimal[] amount = new BigDecimal[1];
        jdbc.query(sql, params, rs -> {
            count[0] = rs.getLong("receipts");
            amount[0] = money(rs, "amount");
        });
        String quantitySql = """
        SELECT COALESCE(SUM(d.quantity),0) quantity
        FROM purchase_receipt_details d JOIN purchase_receipts r ON r.receipt_id=d.receipt_id
        WHERE r.status='COMPLETED' AND r.created_at >= :from AND r.created_at < :until
        """;
        Long quantity = jdbc.queryForObject(quantitySql, params, Long.class);
        return new StatisticsReport.Purchase(
            count[0],
            amount[0],
            quantity == null ? 0 : quantity
        );
    }

    public List<DailyPurchase> purchasesDaily(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql = """
        SELECT DATE(r.created_at) bucket_date, COUNT(*) receipt_count,
               SUM(r.total_amount) amount, COALESCE(SUM(d.quantity),0) quantity
        FROM purchase_receipts r
        LEFT JOIN (SELECT receipt_id, SUM(quantity) quantity FROM purchase_receipt_details
                   GROUP BY receipt_id) d ON d.receipt_id=r.receipt_id
        WHERE r.status='COMPLETED' AND r.created_at >= :from AND r.created_at < :until
        GROUP BY DATE(r.created_at) ORDER BY bucket_date
        """;
        return jdbc.query(sql, range(from, until), (rs, n) ->
            new DailyPurchase(
                rs.getDate("bucket_date").toLocalDate(),
                rs.getLong("receipt_count"),
                money(rs, "amount"),
                rs.getLong("quantity")
            )
        );
    }

    public List<StatisticsReport.Supplier> topSuppliers(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
        SELECT s.supplier_id, s.supplier_name, COUNT(*) receipts, SUM(r.total_amount) amount
        FROM purchase_receipts r JOIN suppliers s ON s.supplier_id=r.supplier_id
        WHERE r.status='COMPLETED' AND r.created_at >= :from AND r.created_at < :until
        GROUP BY s.supplier_id, s.supplier_name
        ORDER BY amount DESC, receipts DESC, s.supplier_id LIMIT :limit
        """;
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.Supplier(
                    rs.getLong("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getLong("receipts"),
                    money(rs, "amount")
                )
        );
    }

    public List<StatisticsReport.Voucher> topVouchers(
        LocalDateTime from,
        LocalDateTime until,
        int limit,
        boolean byDiscount
    ) {
        String sql =
            """
            SELECT v.voucher_id, v.code, COUNT(*) order_count, SUM(o.discount_amount) discount
            FROM orders o JOIN vouchers v ON v.voucher_id=o.voucher_id
            WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
            GROUP BY v.voucher_id, v.code
            ORDER BY
            """ +
            (byDiscount
                ? " discount DESC, order_count DESC"
                : " order_count DESC, discount DESC") +
            ", v.voucher_id LIMIT :limit";
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.Voucher(
                    rs.getLong("voucher_id"),
                    rs.getString("code"),
                    rs.getLong("order_count"),
                    money(rs, "discount")
                )
        );
    }

    public PromotionAggregate promotions(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql = """
        SELECT COALESCE(SUM(d.discount_amount*d.quantity),0) discount,
               COALESCE(SUM(CASE WHEN d.discount_amount>0 THEN d.quantity ELSE 0 END),0) quantity
        FROM order_details d JOIN orders o ON o.order_id=d.order_id
        WHERE o.status='DELIVERED' AND o.created_at >= :from AND o.created_at < :until
        """;
        return jdbc.queryForObject(sql, range(from, until), (rs, n) ->
            new PromotionAggregate(
                money(rs, "discount"),
                rs.getLong("quantity")
            )
        );
    }

    public List<StatisticsReport.PromotionProduct> topPromotionProducts(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
        SELECT p.product_id, p.product_name, SUM(d.quantity) quantity,
               SUM(d.discount_amount*d.quantity) discount
        FROM order_details d JOIN orders o ON o.order_id=d.order_id
          JOIN product_variants v ON v.variant_id=d.variant_id
          JOIN products p ON p.product_id=v.product_id
        WHERE o.status='DELIVERED' AND d.discount_amount>0
          AND o.created_at >= :from AND o.created_at < :until
        GROUP BY p.product_id, p.product_name
        ORDER BY discount DESC, quantity DESC, p.product_id LIMIT :limit
        """;
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.PromotionProduct(
                    rs.getLong("product_id"),
                    rs.getString("product_name"),
                    rs.getLong("quantity"),
                    money(rs, "discount")
                )
        );
    }

    public List<StatisticsReport.OrderPromotion> topOrderPromotions(
        LocalDateTime from,
        LocalDateTime until,
        int limit,
        boolean byDiscount
    ) {
        String sql =
            """
            SELECT order_promotion_id, order_promotion_name, COUNT(*) order_count,
                   SUM(order_promotion_discount) discount
            FROM orders
            WHERE status='DELIVERED' AND order_promotion_discount>0
              AND created_at >= :from AND created_at < :until
            GROUP BY order_promotion_id, order_promotion_name
            ORDER BY
            """ +
            (byDiscount
                ? " discount DESC, order_count DESC"
                : " order_count DESC, discount DESC") +
            " LIMIT :limit";
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", limit),
            (rs, n) ->
                new StatisticsReport.OrderPromotion(
                    (Long) rs.getObject("order_promotion_id"),
                    rs.getString("order_promotion_name"),
                    rs.getLong("order_count"),
                    money(rs, "discount")
                )
        );
    }

    public long customersCount() {
        Long count = jdbc
            .getJdbcTemplate()
            .queryForObject("SELECT COUNT(*) FROM customers", Long.class);
        return count == null ? 0 : count;
    }

    public long customersCreated(LocalDateTime from, LocalDateTime until) {
        Long count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM customers WHERE created_at >= :from AND created_at < :until",
            range(from, until),
            Long.class
        );
        return count == null ? 0 : count;
    }

    public List<DailyCustomers> customersDaily(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql = """
        SELECT DATE(created_at) bucket_date, COUNT(*) customers FROM customers
        WHERE created_at >= :from AND created_at < :until
        GROUP BY DATE(created_at) ORDER BY bucket_date
        """;
        return jdbc.query(sql, range(from, until), (rs, n) ->
            new DailyCustomers(
                rs.getDate("bucket_date").toLocalDate(),
                rs.getLong("customers")
            )
        );
    }

    public List<ChannelAggregate> channelPerformance(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String sql = """
        SELECT CASE WHEN sales_channel = 'UNKNOWN' THEN 'MOBILE' ELSE sales_channel END as sales_channel,
               COUNT(DISTINCT customer_id) buyers,
               COUNT(*) total_orders,
               COALESCE(SUM(CASE WHEN status='DELIVERED' THEN 1 ELSE 0 END),0) delivered,
               COALESCE(SUM(CASE WHEN status='CANCELLED' THEN 1 ELSE 0 END),0) cancelled,
               COALESCE(SUM(CASE WHEN status='DELIVERED' THEN final_amount ELSE 0 END),0) revenue
        FROM orders
        WHERE created_at >= :from AND created_at < :until
        GROUP BY CASE WHEN sales_channel = 'UNKNOWN' THEN 'MOBILE' ELSE sales_channel END
        """;
        return jdbc.query(sql, range(from, until), (rs, n) ->
            new ChannelAggregate(
                SalesChannel.valueOf(rs.getString("sales_channel")),
                rs.getLong("buyers"),
                rs.getLong("total_orders"),
                rs.getLong("delivered"),
                rs.getLong("cancelled"),
                money(rs, "revenue")
            )
        );
    }

    public long activeProducts() {
        Long count = jdbc
            .getJdbcTemplate()
            .queryForObject(
                "SELECT COUNT(*) FROM products WHERE status='ACTIVE'",
                Long.class
            );
        return count == null ? 0 : count;
    }

    public long draftReceipts() {
        Long count = jdbc
            .getJdbcTemplate()
            .queryForObject(
                "SELECT COUNT(*) FROM purchase_receipts WHERE status='DRAFT'",
                Long.class
            );
        return count == null ? 0 : count;
    }

    public StatisticsReport.Engagement engagement(LocalDateTime onlineSince) {
        String sql = """
        SELECT
          (SELECT COUNT(*) FROM customer_activity a
           JOIN customers c ON c.user_id=a.user_id WHERE a.last_seen_at>=:onlineSince) online_customers,
          (SELECT COUNT(DISTINCT user_id) FROM customer_cart_items) cart_customers,
          (SELECT COUNT(DISTINCT v.product_id) FROM customer_cart_items i
           JOIN product_variants v ON v.variant_id=i.variant_id) cart_products,
          (SELECT COALESCE(SUM(quantity),0) FROM customer_cart_items) cart_quantity
        """;
        return jdbc.queryForObject(
            sql,
            new MapSqlParameterSource("onlineSince", onlineSince),
            (rs, n) ->
                new StatisticsReport.Engagement(
                    rs.getLong("online_customers"),
                    rs.getLong("cart_customers"),
                    rs.getLong("cart_products"),
                    rs.getLong("cart_quantity")
                )
        );
    }

    public List<StatisticsReport.OnlineCustomer> onlineCustomers(
        LocalDateTime onlineSince,
        int limit
    ) {
        String sql = """
        SELECT c.customer_id, c.customer_name, u.username, a.last_seen_at,
               COUNT(DISTINCT i.variant_id) distinct_items, COALESCE(SUM(i.quantity),0) quantity
        FROM customer_activity a
        JOIN users u ON u.user_id=a.user_id
        JOIN customers c ON c.user_id=a.user_id
        LEFT JOIN customer_cart_items i ON i.user_id=a.user_id
        WHERE a.last_seen_at>=:onlineSince
        GROUP BY c.customer_id,c.customer_name,u.username,a.last_seen_at
        ORDER BY a.last_seen_at DESC LIMIT :limit
        """;
        var params = new MapSqlParameterSource(
            "onlineSince",
            onlineSince
        ).addValue("limit", limit);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.OnlineCustomer(
                rs.getLong("customer_id"),
                rs.getString("customer_name"),
                rs.getString("username"),
                rs.getTimestamp("last_seen_at").toLocalDateTime(),
                rs.getLong("distinct_items"),
                rs.getLong("quantity")
            )
        );
    }

    public List<StatisticsReport.CartInterest> cartInterest(int limit) {
        String sql = """
        SELECT p.product_id,p.product_name,COUNT(DISTINCT i.user_id) customer_count,
               SUM(i.quantity) quantity
        FROM customer_cart_items i
        JOIN product_variants v ON v.variant_id=i.variant_id
        JOIN products p ON p.product_id=v.product_id
        GROUP BY p.product_id,p.product_name
        ORDER BY customer_count DESC,quantity DESC,p.product_id
        LIMIT :limit
        """;
        return jdbc.query(
            sql,
            new MapSqlParameterSource("limit", limit),
            (rs, n) ->
                new StatisticsReport.CartInterest(
                    rs.getLong("product_id"),
                    rs.getString("product_name"),
                    rs.getLong("customer_count"),
                    rs.getLong("quantity")
                )
        );
    }

    public List<Integer> availableYears() {
        String sql = """
            SELECT DISTINCT YEAR(created_at) AS y FROM orders
            UNION
            SELECT DISTINCT YEAR(created_at) AS y FROM purchase_receipts
            ORDER BY y DESC
            """;
        List<Integer> dbYears = jdbc.query(sql, (rs, n) -> rs.getInt("y"));
        java.util.Set<Integer> yearsSet = new java.util.TreeSet<>(Collections.reverseOrder());
        yearsSet.addAll(dbYears);

        int currentYear = LocalDate.now().getYear();
        // Luôn hỗ trợ chọn ít nhất 5 năm gần đây (quá khứ đến hiện tại)
        for (int i = 0; i <= 5; i++) {
            yearsSet.add(currentYear - i);
        }

        return new ArrayList<>(yearsSet);
    }

    public List<StatisticsReport.DailyInvoiceSummary> dailyInvoices(
        LocalDateTime from,
        LocalDateTime until
    ) {
        String orderSql = """
            SELECT DATE(created_at) AS bucket_date,
                   COUNT(*) AS total_orders,
                   COALESCE(SUM(CASE WHEN status='DELIVERED' THEN 1 ELSE 0 END), 0) AS delivered_orders,
                   COALESCE(SUM(CASE WHEN status='CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_orders,
                   COALESCE(SUM(total_amount), 0) AS total_amount,
                   COALESCE(SUM(discount_amount + order_promotion_discount), 0) AS discount_amount,
                   COALESCE(SUM(CASE WHEN status='DELIVERED' THEN final_amount ELSE 0 END), 0) AS final_amount
            FROM orders
            WHERE created_at >= :from AND created_at < :until
            GROUP BY DATE(created_at)
            """;

        record OrderDailyAgg(
            LocalDate date,
            long totalOrders,
            long deliveredOrders,
            long cancelledOrders,
            BigDecimal totalAmount,
            BigDecimal discountAmount,
            BigDecimal finalAmount
        ) {}

        Map<LocalDate, OrderDailyAgg> orderMap = new HashMap<>();
        jdbc.query(orderSql, range(from, until), rs -> {
            LocalDate d = rs.getDate("bucket_date").toLocalDate();
            orderMap.put(d, new OrderDailyAgg(
                d,
                rs.getLong("total_orders"),
                rs.getLong("delivered_orders"),
                rs.getLong("cancelled_orders"),
                money(rs, "total_amount"),
                money(rs, "discount_amount"),
                money(rs, "final_amount")
            ));
        });

        String purchaseSql = """
            SELECT DATE(created_at) AS bucket_date,
                   COALESCE(SUM(total_amount), 0) AS expense
            FROM purchase_receipts
            WHERE status = 'COMPLETED' AND created_at >= :from AND created_at < :until
            GROUP BY DATE(created_at)
            """;

        Map<LocalDate, BigDecimal> expenseMap = new HashMap<>();
        jdbc.query(purchaseSql, range(from, until), rs -> {
            LocalDate d = rs.getDate("bucket_date").toLocalDate();
            expenseMap.put(d, money(rs, "expense"));
        });

        java.util.Set<LocalDate> allDates = new java.util.TreeSet<>(java.util.Collections.reverseOrder());
        allDates.addAll(orderMap.keySet());
        allDates.addAll(expenseMap.keySet());

        List<StatisticsReport.DailyInvoiceSummary> result = new ArrayList<>();
        for (LocalDate d : allDates) {
            OrderDailyAgg ord = orderMap.get(d);
            long totalOrders = ord != null ? ord.totalOrders() : 0L;
            long deliveredOrders = ord != null ? ord.deliveredOrders() : 0L;
            long cancelledOrders = ord != null ? ord.cancelledOrders() : 0L;
            BigDecimal totalAmount = ord != null ? ord.totalAmount() : BigDecimal.ZERO;
            BigDecimal discountAmount = ord != null ? ord.discountAmount() : BigDecimal.ZERO;
            BigDecimal revenue = ord != null ? ord.finalAmount() : BigDecimal.ZERO;
            BigDecimal expense = expenseMap.getOrDefault(d, BigDecimal.ZERO);
            BigDecimal profit = revenue.subtract(expense);

            result.add(new StatisticsReport.DailyInvoiceSummary(
                d,
                totalOrders,
                deliveredOrders,
                cancelledOrders,
                totalAmount,
                discountAmount,
                revenue,
                expense,
                profit
            ));
        }
        return result;
    }

    public List<StatisticsReport.InvoiceRecord> invoiceList(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
            SELECT o.order_id, o.created_at, c.customer_id, c.customer_name,
                   COALESCE(c.phone, u.phone) AS phone,
                   o.status, o.sales_channel,
                   o.total_amount, o.discount_amount, o.order_promotion_discount,
                   o.shipping_fee, o.final_amount,
                   COALESCE(o.confirmed_by_name, cu.full_name, cu.username) AS confirmed_by_name
            FROM orders o
            JOIN customers c ON c.customer_id = o.customer_id
            LEFT JOIN users u ON u.user_id = c.user_id
            LEFT JOIN users cu ON cu.user_id = o.confirmed_by_user_id
            WHERE o.created_at >= :from AND o.created_at < :until
            ORDER BY o.created_at DESC, o.order_id DESC
            LIMIT :limit
            """;
        return jdbc.query(sql, range(from, until).addValue("limit", Math.max(limit, 100)), (rs, n) -> {
            String channelStr = rs.getString("sales_channel");
            SalesChannel channel = SalesChannel.MOBILE;
            if (channelStr != null) {
                try {
                    channel = SalesChannel.valueOf(channelStr);
                } catch (Exception ignored) {}
            }
            return new StatisticsReport.InvoiceRecord(
                rs.getLong("order_id"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getLong("customer_id"),
                rs.getString("customer_name"),
                rs.getString("phone"),
                OrderStatus.valueOf(rs.getString("status")),
                channel,
                money(rs, "total_amount"),
                money(rs, "discount_amount"),
                money(rs, "order_promotion_discount"),
                money(rs, "shipping_fee"),
                money(rs, "final_amount"),
                rs.getString("confirmed_by_name")
            );
        });
    }

    public List<StatisticsReport.PeriodFinancialSummary> financialByQuarter(int year) {
        String orderSql = """
            SELECT QUARTER(created_at) AS q, COUNT(*) AS cnt, COALESCE(SUM(final_amount), 0) AS amount
            FROM orders
            WHERE status = 'DELIVERED' AND YEAR(created_at) = :year
            GROUP BY QUARTER(created_at)
            """;
        Map<Integer, Long> orderCounts = new HashMap<>();
        Map<Integer, BigDecimal> revenues = new HashMap<>();
        jdbc.query(orderSql, new MapSqlParameterSource("year", year), rs -> {
            int q = rs.getInt("q");
            orderCounts.put(q, rs.getLong("cnt"));
            revenues.put(q, money(rs, "amount"));
        });

        String purchaseSql = """
            SELECT QUARTER(created_at) AS q, COUNT(*) AS cnt, COALESCE(SUM(total_amount), 0) AS amount
            FROM purchase_receipts
            WHERE status = 'COMPLETED' AND YEAR(created_at) = :year
            GROUP BY QUARTER(created_at)
            """;
        Map<Integer, Long> receiptCounts = new HashMap<>();
        Map<Integer, BigDecimal> expenses = new HashMap<>();
        jdbc.query(purchaseSql, new MapSqlParameterSource("year", year), rs -> {
            int q = rs.getInt("q");
            receiptCounts.put(q, rs.getLong("cnt"));
            expenses.put(q, money(rs, "amount"));
        });

        List<StatisticsReport.PeriodFinancialSummary> list = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalReceipts = 0;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (int q = 1; q <= 4; q++) {
            long orders = orderCounts.getOrDefault(q, 0L);
            BigDecimal rev = revenues.getOrDefault(q, BigDecimal.ZERO);
            long receipts = receiptCounts.getOrDefault(q, 0L);
            BigDecimal exp = expenses.getOrDefault(q, BigDecimal.ZERO);
            BigDecimal profit = rev.subtract(exp);
            BigDecimal margin = rev.compareTo(BigDecimal.ZERO) > 0
                ? profit.multiply(BigDecimal.valueOf(100)).divide(rev, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            totalOrders += orders;
            totalRevenue = totalRevenue.add(rev);
            totalReceipts += receipts;
            totalExpense = totalExpense.add(exp);

            list.add(new StatisticsReport.PeriodFinancialSummary(
                "Q" + q,
                "Quý " + q + " (Năm " + year + ")",
                orders,
                rev,
                receipts,
                exp,
                profit,
                margin
            ));
        }

        BigDecimal totalProfit = totalRevenue.subtract(totalExpense);
        BigDecimal totalMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
            ? totalProfit.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        list.add(new StatisticsReport.PeriodFinancialSummary(
            "TOTAL",
            "Tổng cả năm " + year,
            totalOrders,
            totalRevenue,
            totalReceipts,
            totalExpense,
            totalProfit,
            totalMargin
        ));

        return list;
    }

    public List<StatisticsReport.PeriodFinancialSummary> financialByMonth(int year) {
        String orderSql = """
            SELECT MONTH(created_at) AS m, COUNT(*) AS cnt, COALESCE(SUM(final_amount), 0) AS amount
            FROM orders
            WHERE status = 'DELIVERED' AND YEAR(created_at) = :year
            GROUP BY MONTH(created_at)
            """;
        Map<Integer, Long> orderCounts = new HashMap<>();
        Map<Integer, BigDecimal> revenues = new HashMap<>();
        jdbc.query(orderSql, new MapSqlParameterSource("year", year), rs -> {
            int m = rs.getInt("m");
            orderCounts.put(m, rs.getLong("cnt"));
            revenues.put(m, money(rs, "amount"));
        });

        String purchaseSql = """
            SELECT MONTH(created_at) AS m, COUNT(*) AS cnt, COALESCE(SUM(total_amount), 0) AS amount
            FROM purchase_receipts
            WHERE status = 'COMPLETED' AND YEAR(created_at) = :year
            GROUP BY MONTH(created_at)
            """;
        Map<Integer, Long> receiptCounts = new HashMap<>();
        Map<Integer, BigDecimal> expenses = new HashMap<>();
        jdbc.query(purchaseSql, new MapSqlParameterSource("year", year), rs -> {
            int m = rs.getInt("m");
            receiptCounts.put(m, rs.getLong("cnt"));
            expenses.put(m, money(rs, "amount"));
        });

        List<StatisticsReport.PeriodFinancialSummary> list = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalReceipts = 0;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (int m = 1; m <= 12; m++) {
            long orders = orderCounts.getOrDefault(m, 0L);
            BigDecimal rev = revenues.getOrDefault(m, BigDecimal.ZERO);
            long receipts = receiptCounts.getOrDefault(m, 0L);
            BigDecimal exp = expenses.getOrDefault(m, BigDecimal.ZERO);
            BigDecimal profit = rev.subtract(exp);
            BigDecimal margin = rev.compareTo(BigDecimal.ZERO) > 0
                ? profit.multiply(BigDecimal.valueOf(100)).divide(rev, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            totalOrders += orders;
            totalRevenue = totalRevenue.add(rev);
            totalReceipts += receipts;
            totalExpense = totalExpense.add(exp);

            list.add(new StatisticsReport.PeriodFinancialSummary(
                String.format("T%02d", m),
                String.format("Tháng %02d/%d", m, year),
                orders,
                rev,
                receipts,
                exp,
                profit,
                margin
            ));
        }

        BigDecimal totalProfit = totalRevenue.subtract(totalExpense);
        BigDecimal totalMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
            ? totalProfit.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        list.add(new StatisticsReport.PeriodFinancialSummary(
            "TOTAL",
            "Tổng cả năm " + year,
            totalOrders,
            totalRevenue,
            totalReceipts,
            totalExpense,
            totalProfit,
            totalMargin
        ));

        return list;
    }

    public List<StatisticsReport.PeriodFinancialSummary> financialByYear() {
        String orderSql = """
            SELECT YEAR(created_at) AS y, COUNT(*) AS cnt, COALESCE(SUM(final_amount), 0) AS amount
            FROM orders
            WHERE status = 'DELIVERED'
            GROUP BY YEAR(created_at)
            ORDER BY y DESC
            """;
        Map<Integer, Long> orderCounts = new HashMap<>();
        Map<Integer, BigDecimal> revenues = new HashMap<>();
        List<Integer> years = new ArrayList<>();
        jdbc.query(orderSql, rs -> {
            int y = rs.getInt("y");
            if (!years.contains(y)) years.add(y);
            orderCounts.put(y, rs.getLong("cnt"));
            revenues.put(y, money(rs, "amount"));
        });

        String purchaseSql = """
            SELECT YEAR(created_at) AS y, COUNT(*) AS cnt, COALESCE(SUM(total_amount), 0) AS amount
            FROM purchase_receipts
            WHERE status = 'COMPLETED'
            GROUP BY YEAR(created_at)
            """;
        Map<Integer, Long> receiptCounts = new HashMap<>();
        Map<Integer, BigDecimal> expenses = new HashMap<>();
        jdbc.query(purchaseSql, rs -> {
            int y = rs.getInt("y");
            if (!years.contains(y)) years.add(y);
            receiptCounts.put(y, rs.getLong("cnt"));
            expenses.put(y, money(rs, "amount"));
        });

        Collections.sort(years, Collections.reverseOrder());
        if (years.isEmpty()) years.add(LocalDate.now().getYear());

        List<StatisticsReport.PeriodFinancialSummary> list = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalReceipts = 0;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (int y : years) {
            long orders = orderCounts.getOrDefault(y, 0L);
            BigDecimal rev = revenues.getOrDefault(y, BigDecimal.ZERO);
            long receipts = receiptCounts.getOrDefault(y, 0L);
            BigDecimal exp = expenses.getOrDefault(y, BigDecimal.ZERO);
            BigDecimal profit = rev.subtract(exp);
            BigDecimal margin = rev.compareTo(BigDecimal.ZERO) > 0
                ? profit.multiply(BigDecimal.valueOf(100)).divide(rev, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            totalOrders += orders;
            totalRevenue = totalRevenue.add(rev);
            totalReceipts += receipts;
            totalExpense = totalExpense.add(exp);

            list.add(new StatisticsReport.PeriodFinancialSummary(
                String.valueOf(y),
                "Năm " + y,
                orders,
                rev,
                receipts,
                exp,
                profit,
                margin
            ));
        }

        BigDecimal totalProfit = totalRevenue.subtract(totalExpense);
        BigDecimal totalMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
            ? totalProfit.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        list.add(new StatisticsReport.PeriodFinancialSummary(
            "TOTAL",
            "Tổng tất cả các năm",
            totalOrders,
            totalRevenue,
            totalReceipts,
            totalExpense,
            totalProfit,
            totalMargin
        ));

        return list;
    }

    public List<StatisticsReport.ProductQuarterMatrix> productQuarterMatrix(int year, Long categoryId) {
        String sql = """
            SELECT 
                p.product_id,
                p.product_name,
                COALESCE(c.category_name, 'Chưa phân loại') AS category_name,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 THEN d.subtotal ELSE 0 END), 0) AS q1_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 THEN d.quantity ELSE 0 END), 0) AS q1_quantity,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 THEN d.subtotal ELSE 0 END), 0) AS q2_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 THEN d.quantity ELSE 0 END), 0) AS q2_quantity,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 THEN d.subtotal ELSE 0 END), 0) AS q3_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 THEN d.quantity ELSE 0 END), 0) AS q3_quantity,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 THEN d.subtotal ELSE 0 END), 0) AS q4_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 THEN d.quantity ELSE 0 END), 0) AS q4_quantity,
                COALESCE(SUM(d.subtotal), 0) AS total_revenue,
                COALESCE(SUM(d.quantity), 0) AS total_quantity
            FROM products p
            LEFT JOIN categories c ON c.category_id = p.category_id
            JOIN product_variants v ON v.product_id = p.product_id
            JOIN order_details d ON d.variant_id = v.variant_id
            JOIN orders o ON o.order_id = d.order_id
            WHERE o.status = 'DELIVERED' 
              AND YEAR(o.created_at) = :year
              AND (:categoryId IS NULL OR p.category_id = :categoryId)
            GROUP BY p.product_id, p.product_name, c.category_name
            ORDER BY total_revenue DESC, p.product_id
            """;
        var params = new MapSqlParameterSource()
            .addValue("year", year)
            .addValue("categoryId", categoryId);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.ProductQuarterMatrix(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getString("category_name"),
                money(rs, "q1_revenue"),
                rs.getLong("q1_quantity"),
                money(rs, "q2_revenue"),
                rs.getLong("q2_quantity"),
                money(rs, "q3_revenue"),
                rs.getLong("q3_quantity"),
                money(rs, "q4_revenue"),
                rs.getLong("q4_quantity"),
                money(rs, "total_revenue"),
                rs.getLong("total_quantity")
            )
        );
    }

    public StatisticsReport.ProductQuarterTotals calculateProductQuarterTotals(
        List<StatisticsReport.ProductQuarterMatrix> list
    ) {
        BigDecimal q1Rev = BigDecimal.ZERO;
        long q1Qty = 0;
        BigDecimal q2Rev = BigDecimal.ZERO;
        long q2Qty = 0;
        BigDecimal q3Rev = BigDecimal.ZERO;
        long q3Qty = 0;
        BigDecimal q4Rev = BigDecimal.ZERO;
        long q4Qty = 0;
        BigDecimal totRev = BigDecimal.ZERO;
        long totQty = 0;

        for (StatisticsReport.ProductQuarterMatrix row : list) {
            q1Rev = q1Rev.add(row.q1Revenue());
            q1Qty += row.q1Quantity();
            q2Rev = q2Rev.add(row.q2Revenue());
            q2Qty += row.q2Quantity();
            q3Rev = q3Rev.add(row.q3Revenue());
            q3Qty += row.q3Quantity();
            q4Rev = q4Rev.add(row.q4Revenue());
            q4Qty += row.q4Quantity();
            totRev = totRev.add(row.totalRevenue());
            totQty += row.totalQuantity();
        }

        return new StatisticsReport.ProductQuarterTotals(
            q1Rev, q1Qty,
            q2Rev, q2Qty,
            q3Rev, q3Qty,
            q4Rev, q4Qty,
            totRev, totQty
        );
    }

    public List<StatisticsReport.CustomerQuarterMatrix> customerQuarterMatrix(int year) {
        String sql = """
            SELECT 
                c.customer_id,
                c.customer_name,
                COALESCE(c.phone, u.phone) AS phone,
                u.email,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q1_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q1_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q2_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q2_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q3_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q3_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q4_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q4_orders,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS total_revenue,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS total_orders
            FROM customers c
            LEFT JOIN users u ON u.user_id = c.user_id
            JOIN orders o ON o.customer_id = c.customer_id
            WHERE YEAR(o.created_at) = :year
            GROUP BY c.customer_id, c.customer_name, COALESCE(c.phone, u.phone), u.email
            HAVING total_orders > 0 OR total_revenue > 0
            ORDER BY total_revenue DESC, total_orders DESC, c.customer_id
            """;
        var params = new MapSqlParameterSource("year", year);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.CustomerQuarterMatrix(
                rs.getLong("customer_id"),
                rs.getString("customer_name"),
                rs.getString("phone"),
                rs.getString("email"),
                money(rs, "q1_revenue"),
                rs.getLong("q1_orders"),
                money(rs, "q2_revenue"),
                rs.getLong("q2_orders"),
                money(rs, "q3_revenue"),
                rs.getLong("q3_orders"),
                money(rs, "q4_revenue"),
                rs.getLong("q4_orders"),
                money(rs, "total_revenue"),
                rs.getLong("total_orders")
            )
        );
    }

    public StatisticsReport.CustomerQuarterTotals calculateCustomerQuarterTotals(
        List<StatisticsReport.CustomerQuarterMatrix> list
    ) {
        BigDecimal q1Rev = BigDecimal.ZERO;
        long q1Orders = 0;
        BigDecimal q2Rev = BigDecimal.ZERO;
        long q2Orders = 0;
        BigDecimal q3Rev = BigDecimal.ZERO;
        long q3Orders = 0;
        BigDecimal q4Rev = BigDecimal.ZERO;
        long q4Orders = 0;
        BigDecimal totRev = BigDecimal.ZERO;
        long totOrders = 0;

        for (StatisticsReport.CustomerQuarterMatrix row : list) {
            q1Rev = q1Rev.add(row.q1Revenue());
            q1Orders += row.q1Orders();
            q2Rev = q2Rev.add(row.q2Revenue());
            q2Orders += row.q2Orders();
            q3Rev = q3Rev.add(row.q3Revenue());
            q3Orders += row.q3Orders();
            q4Rev = q4Rev.add(row.q4Revenue());
            q4Orders += row.q4Orders();
            totRev = totRev.add(row.totalRevenue());
            totOrders += row.totalOrders();
        }

        return new StatisticsReport.CustomerQuarterTotals(
            q1Rev, q1Orders,
            q2Rev, q2Orders,
            q3Rev, q3Orders,
            q4Rev, q4Orders,
            totRev, totOrders
        );
    }

    public List<StatisticsReport.ProductQuarterMatrix> productPeriodSummary(
        LocalDateTime from,
        LocalDateTime until,
        Long categoryId
    ) {
        String sql = """
            SELECT
                p.product_id,
                p.product_name,
                COALESCE(c.category_name, 'Chưa phân loại') AS category_name,
                COALESCE(SUM(d.subtotal), 0) AS total_revenue,
                COALESCE(SUM(d.quantity), 0) AS total_quantity
            FROM products p
            LEFT JOIN categories c ON c.category_id = p.category_id
            JOIN product_variants v ON v.product_id = p.product_id
            JOIN order_details d ON d.variant_id = v.variant_id
            JOIN orders o ON o.order_id = d.order_id
            WHERE o.status = 'DELIVERED'
              AND o.created_at >= :from AND o.created_at < :until
              AND (:categoryId IS NULL OR p.category_id = :categoryId)
            GROUP BY p.product_id, p.product_name, c.category_name
            ORDER BY total_revenue DESC, p.product_id
            """;
        var params = range(from, until).addValue("categoryId", categoryId);
        return jdbc.query(sql, params, (rs, n) ->
            new StatisticsReport.ProductQuarterMatrix(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getString("category_name"),
                BigDecimal.ZERO, 0L,
                BigDecimal.ZERO, 0L,
                BigDecimal.ZERO, 0L,
                BigDecimal.ZERO, 0L,
                money(rs, "total_revenue"),
                rs.getLong("total_quantity")
            )
        );
    }

    public record CustomerMonthMatrix(
        long customerId,
        String customerName,
        String phone,
        String email,
        BigDecimal[] monthRevenues,
        long[] monthOrders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record CustomerMonthTotals(
        BigDecimal[] monthRevenues,
        long[] monthOrders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record ProductMonthMatrix(
        long productId,
        String productName,
        String categoryName,
        BigDecimal[] monthRevenues,
        long[] monthQuantities,
        BigDecimal totalRevenue,
        long totalQuantity
    ) {}

    public record ProductMonthTotals(
        BigDecimal[] monthRevenues,
        long[] monthQuantities,
        BigDecimal totalRevenue,
        long totalQuantity
    ) {}

    public List<CustomerMonthMatrix> customerMonthMatrix(int year) {
        StringBuilder sb = new StringBuilder("""
            SELECT
                c.customer_id,
                c.customer_name,
                COALESCE(c.phone, u.phone) AS phone,
                u.email,
            """);
        for (int m = 1; m <= 12; m++) {
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS m").append(m).append("_rev,\n");
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS m").append(m).append("_ord,\n");
        }
        sb.append("""
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS total_revenue,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS total_orders
            FROM customers c
            LEFT JOIN users u ON u.user_id = c.user_id
            JOIN orders o ON o.customer_id = c.customer_id
            WHERE YEAR(o.created_at) = :year
            GROUP BY c.customer_id, c.customer_name, COALESCE(c.phone, u.phone), u.email
            HAVING total_orders > 0 OR total_revenue > 0
            ORDER BY total_revenue DESC, c.customer_id
            """);
        return jdbc.query(sb.toString(), new MapSqlParameterSource("year", year), (rs, n) -> {
            BigDecimal[] revs = new BigDecimal[12];
            long[] ords = new long[12];
            for (int m = 1; m <= 12; m++) {
                revs[m - 1] = money(rs, "m" + m + "_rev");
                ords[m - 1] = rs.getLong("m" + m + "_ord");
            }
            return new CustomerMonthMatrix(
                rs.getLong("customer_id"),
                rs.getString("customer_name"),
                rs.getString("phone"),
                rs.getString("email"),
                revs,
                ords,
                money(rs, "total_revenue"),
                rs.getLong("total_orders")
            );
        });
    }

    public CustomerMonthTotals calculateCustomerMonthTotals(List<CustomerMonthMatrix> list) {
        BigDecimal[] revs = new BigDecimal[12];
        long[] ords = new long[12];
        for (int i = 0; i < 12; i++) revs[i] = BigDecimal.ZERO;
        BigDecimal totRev = BigDecimal.ZERO;
        long totOrd = 0;
        for (CustomerMonthMatrix row : list) {
            for (int i = 0; i < 12; i++) {
                revs[i] = revs[i].add(row.monthRevenues()[i]);
                ords[i] += row.monthOrders()[i];
            }
            totRev = totRev.add(row.totalRevenue());
            totOrd += row.totalOrders();
        }
        return new CustomerMonthTotals(revs, ords, totRev, totOrd);
    }

    public List<ProductMonthMatrix> productMonthMatrix(int year, Long categoryId) {
        StringBuilder sb = new StringBuilder("""
            SELECT
                p.product_id,
                p.product_name,
                COALESCE(c.category_name, 'Chưa phân loại') AS category_name,
            """);
        for (int m = 1; m <= 12; m++) {
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" THEN d.subtotal ELSE 0 END), 0) AS m").append(m).append("_rev,\n");
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" THEN d.quantity ELSE 0 END), 0) AS m").append(m).append("_qty,\n");
        }
        sb.append("""
                COALESCE(SUM(d.subtotal), 0) AS total_revenue,
                COALESCE(SUM(d.quantity), 0) AS total_quantity
            FROM products p
            LEFT JOIN categories c ON c.category_id = p.category_id
            JOIN product_variants v ON v.product_id = p.product_id
            JOIN order_details d ON d.variant_id = v.variant_id
            JOIN orders o ON o.order_id = d.order_id
            WHERE o.status = 'DELIVERED'
              AND YEAR(o.created_at) = :year
              AND (:categoryId IS NULL OR p.category_id = :categoryId)
            GROUP BY p.product_id, p.product_name, c.category_name
            ORDER BY total_revenue DESC, p.product_id
            """);
        var params = new MapSqlParameterSource()
            .addValue("year", year)
            .addValue("categoryId", categoryId);
        return jdbc.query(sb.toString(), params, (rs, n) -> {
            BigDecimal[] revs = new BigDecimal[12];
            long[] qtys = new long[12];
            for (int m = 1; m <= 12; m++) {
                revs[m - 1] = money(rs, "m" + m + "_rev");
                qtys[m - 1] = rs.getLong("m" + m + "_qty");
            }
            return new ProductMonthMatrix(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getString("category_name"),
                revs,
                qtys,
                money(rs, "total_revenue"),
                rs.getLong("total_quantity")
            );
        });
    }

    public ProductMonthTotals calculateProductMonthTotals(List<ProductMonthMatrix> list) {
        BigDecimal[] revs = new BigDecimal[12];
        long[] qtys = new long[12];
        for (int i = 0; i < 12; i++) revs[i] = BigDecimal.ZERO;
        BigDecimal totRev = BigDecimal.ZERO;
        long totQty = 0;
        for (ProductMonthMatrix row : list) {
            for (int i = 0; i < 12; i++) {
                revs[i] = revs[i].add(row.monthRevenues()[i]);
                qtys[i] += row.monthQuantities()[i];
            }
            totRev = totRev.add(row.totalRevenue());
            totQty += row.totalQuantity();
        }
        return new ProductMonthTotals(revs, qtys, totRev, totQty);
    }

    public List<StatisticsReport.StaffActivity> staffActivities(
        LocalDateTime from,
        LocalDateTime until
    ) {
        Map<String, StatisticsReport.StaffActivity> merged = new java.util.LinkedHashMap<>();

        String orderSql = """
            SELECT o.confirmed_by_user_id AS uid,
                   COALESCE(o.confirmed_by_name, u.full_name, u.username, 'Không rõ') AS staff_name,
                   u.username AS username,
                   r.role_name AS role_name,
                   COUNT(*) AS order_count,
                   COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN o.final_amount ELSE 0 END), 0) AS order_amount
            FROM orders o
            LEFT JOIN users u ON u.user_id = o.confirmed_by_user_id
            LEFT JOIN roles r ON r.role_id = u.role_id
            WHERE (o.confirmed_by_user_id IS NOT NULL OR o.confirmed_by_name IS NOT NULL)
              AND COALESCE(o.confirmed_at, o.updated_at, o.created_at) >= :from
              AND COALESCE(o.confirmed_at, o.updated_at, o.created_at) < :until
            GROUP BY o.confirmed_by_user_id,
                     COALESCE(o.confirmed_by_name, u.full_name, u.username, 'Không rõ'),
                     u.username,
                     r.role_name
            """;
        jdbc.query(orderSql, range(from, until), rs -> {
            Long uid = rs.getObject("uid", Long.class);
            String staffName = rs.getString("staff_name");
            String key = uid != null ? "U:" + uid : "N:" + staffName;
            merged.put(
                key,
                new StatisticsReport.StaffActivity(
                    uid,
                    staffName,
                    rs.getString("username"),
                    rs.getString("role_name"),
                    rs.getLong("order_count"),
                    money(rs, "order_amount"),
                    0L,
                    BigDecimal.ZERO,
                    0L
                )
            );
        });

        String cleanReceiptSql = """
            SELECT base.uid,
                   base.staff_name,
                   base.username,
                   base.role_name,
                   COUNT(*) AS receipt_count,
                   COALESCE(SUM(base.total_amount), 0) AS receipt_amount,
                   COALESCE(SUM(base.qty), 0) AS imported_qty
            FROM (
                SELECT pr.receipt_id,
                       COALESCE(pr.completed_by_user_id, pr.user_id) AS uid,
                       COALESCE(pr.completed_by_name, pr.created_by_name, u.full_name, u.username, 'Không rõ') AS staff_name,
                       u.username AS username,
                       r.role_name AS role_name,
                       pr.total_amount,
                       COALESCE((SELECT SUM(d.quantity) FROM purchase_receipt_details d WHERE d.receipt_id = pr.receipt_id), 0) AS qty
                FROM purchase_receipts pr
                LEFT JOIN users u ON u.user_id = COALESCE(pr.completed_by_user_id, pr.user_id)
                LEFT JOIN roles r ON r.role_id = u.role_id
                WHERE pr.status = 'COMPLETED'
                  AND COALESCE(pr.completed_at, pr.created_at) >= :from
                  AND COALESCE(pr.completed_at, pr.created_at) < :until
            ) base
            GROUP BY base.uid, base.staff_name, base.username, base.role_name
            """;
        jdbc.query(cleanReceiptSql, range(from, until), rs -> {
            Long uid = rs.getObject("uid", Long.class);
            String staffName = rs.getString("staff_name");
            String key = uid != null ? "U:" + uid : "N:" + staffName;
            long rCount = rs.getLong("receipt_count");
            BigDecimal rAmount = money(rs, "receipt_amount");
            long rQty = rs.getLong("imported_qty");
            var existing = merged.get(key);
            if (existing == null) {
                merged.put(
                    key,
                    new StatisticsReport.StaffActivity(
                        uid,
                        staffName,
                        rs.getString("username"),
                        rs.getString("role_name"),
                        0L,
                        BigDecimal.ZERO,
                        rCount,
                        rAmount,
                        rQty
                    )
                );
            } else {
                merged.put(
                    key,
                    new StatisticsReport.StaffActivity(
                        existing.userId(),
                        existing.staffName(),
                        existing.username() != null ? existing.username() : rs.getString("username"),
                        existing.roleName() != null ? existing.roleName() : rs.getString("role_name"),
                        existing.confirmedOrders(),
                        existing.confirmedOrderAmount(),
                        existing.completedReceipts() + rCount,
                        existing.completedReceiptAmount().add(rAmount),
                        existing.importedQuantity() + rQty
                    )
                );
            }
        });

        List<StatisticsReport.StaffActivity> result = new ArrayList<>(merged.values());
        result.sort((a, b) -> {
            int cmp = Long.compare(
                b.confirmedOrders() + b.completedReceipts(),
                a.confirmedOrders() + a.completedReceipts()
            );
            return cmp != 0 ? cmp : a.staffName().compareToIgnoreCase(b.staffName());
        });
        return result;
    }

    public record StaffQuarterMatrix(
        long staffId,
        String staffName,
        String username,
        String roleName,
        BigDecimal q1Revenue,
        long q1Orders,
        BigDecimal q2Revenue,
        long q2Orders,
        BigDecimal q3Revenue,
        long q3Orders,
        BigDecimal q4Revenue,
        long q4Orders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record StaffQuarterTotals(
        BigDecimal q1Revenue,
        long q1Orders,
        BigDecimal q2Revenue,
        long q2Orders,
        BigDecimal q3Revenue,
        long q3Orders,
        BigDecimal q4Revenue,
        long q4Orders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record StaffMonthMatrix(
        long staffId,
        String staffName,
        String username,
        String roleName,
        BigDecimal[] monthRevenues,
        long[] monthOrders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record StaffMonthTotals(
        BigDecimal[] monthRevenues,
        long[] monthOrders,
        BigDecimal totalRevenue,
        long totalOrders
    ) {}

    public record StaffPeriodSummary(
        long staffId,
        String staffName,
        String username,
        String roleName,
        long deliveredOrders,
        BigDecimal totalSpent
    ) {}

    public List<StaffQuarterMatrix> staffQuarterMatrix(int year) {
        String sql = """
            SELECT
                u.user_id AS staff_id,
                COALESCE(MAX(o.confirmed_by_name), u.full_name, u.username) AS staff_name,
                u.username,
                r.role_name,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q1_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 1 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q1_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q2_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 2 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q2_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q3_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 3 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q3_orders,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS q4_revenue,
                COALESCE(SUM(CASE WHEN QUARTER(o.created_at) = 4 AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS q4_orders,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS total_revenue,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS total_orders
            FROM users u
            LEFT JOIN roles r ON r.role_id = u.role_id
            JOIN orders o ON o.confirmed_by_user_id = u.user_id
            WHERE YEAR(o.created_at) = :year
            GROUP BY u.user_id, u.full_name, u.username, r.role_name
            HAVING total_orders > 0 OR total_revenue > 0
            ORDER BY total_revenue DESC, total_orders DESC, u.user_id
            """;
        return jdbc.query(sql, new MapSqlParameterSource("year", year), (rs, n) ->
            new StaffQuarterMatrix(
                rs.getLong("staff_id"),
                rs.getString("staff_name"),
                rs.getString("username"),
                rs.getString("role_name"),
                money(rs, "q1_revenue"),
                rs.getLong("q1_orders"),
                money(rs, "q2_revenue"),
                rs.getLong("q2_orders"),
                money(rs, "q3_revenue"),
                rs.getLong("q3_orders"),
                money(rs, "q4_revenue"),
                rs.getLong("q4_orders"),
                money(rs, "total_revenue"),
                rs.getLong("total_orders")
            )
        );
    }

    public StaffQuarterTotals calculateStaffQuarterTotals(List<StaffQuarterMatrix> list) {
        BigDecimal q1Rev = BigDecimal.ZERO;
        long q1Orders = 0;
        BigDecimal q2Rev = BigDecimal.ZERO;
        long q2Orders = 0;
        BigDecimal q3Rev = BigDecimal.ZERO;
        long q3Orders = 0;
        BigDecimal q4Rev = BigDecimal.ZERO;
        long q4Orders = 0;
        BigDecimal totRev = BigDecimal.ZERO;
        long totOrders = 0;
        for (StaffQuarterMatrix row : list) {
            q1Rev = q1Rev.add(row.q1Revenue());
            q1Orders += row.q1Orders();
            q2Rev = q2Rev.add(row.q2Revenue());
            q2Orders += row.q2Orders();
            q3Rev = q3Rev.add(row.q3Revenue());
            q3Orders += row.q3Orders();
            q4Rev = q4Rev.add(row.q4Revenue());
            q4Orders += row.q4Orders();
            totRev = totRev.add(row.totalRevenue());
            totOrders += row.totalOrders();
        }
        return new StaffQuarterTotals(
            q1Rev, q1Orders,
            q2Rev, q2Orders,
            q3Rev, q3Orders,
            q4Rev, q4Orders,
            totRev, totOrders
        );
    }

    public List<StaffMonthMatrix> staffMonthMatrix(int year) {
        StringBuilder sb = new StringBuilder("""
            SELECT
                u.user_id AS staff_id,
                COALESCE(MAX(o.confirmed_by_name), u.full_name, u.username) AS staff_name,
                u.username,
                r.role_name,
            """);
        for (int m = 1; m <= 12; m++) {
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" AND o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS m").append(m).append("_rev,\n");
            sb.append("COALESCE(SUM(CASE WHEN MONTH(o.created_at) = ").append(m)
              .append(" AND o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS m").append(m).append("_ord,\n");
        }
        sb.append("""
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS total_revenue,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS total_orders
            FROM users u
            LEFT JOIN roles r ON r.role_id = u.role_id
            JOIN orders o ON o.confirmed_by_user_id = u.user_id
            WHERE YEAR(o.created_at) = :year
            GROUP BY u.user_id, u.full_name, u.username, r.role_name
            HAVING total_orders > 0 OR total_revenue > 0
            ORDER BY total_revenue DESC, u.user_id
            """);
        return jdbc.query(sb.toString(), new MapSqlParameterSource("year", year), (rs, n) -> {
            BigDecimal[] revs = new BigDecimal[12];
            long[] ords = new long[12];
            for (int m = 1; m <= 12; m++) {
                revs[m - 1] = money(rs, "m" + m + "_rev");
                ords[m - 1] = rs.getLong("m" + m + "_ord");
            }
            return new StaffMonthMatrix(
                rs.getLong("staff_id"),
                rs.getString("staff_name"),
                rs.getString("username"),
                rs.getString("role_name"),
                revs,
                ords,
                money(rs, "total_revenue"),
                rs.getLong("total_orders")
            );
        });
    }

    public StaffMonthTotals calculateStaffMonthTotals(List<StaffMonthMatrix> list) {
        BigDecimal[] revs = new BigDecimal[12];
        long[] ords = new long[12];
        for (int i = 0; i < 12; i++) revs[i] = BigDecimal.ZERO;
        BigDecimal totRev = BigDecimal.ZERO;
        long totOrd = 0;
        for (StaffMonthMatrix row : list) {
            for (int i = 0; i < 12; i++) {
                revs[i] = revs[i].add(row.monthRevenues()[i]);
                ords[i] += row.monthOrders()[i];
            }
            totRev = totRev.add(row.totalRevenue());
            totOrd += row.totalOrders();
        }
        return new StaffMonthTotals(revs, ords, totRev, totOrd);
    }

    public List<StaffPeriodSummary> staffPeriodSummaries(
        LocalDateTime from,
        LocalDateTime until,
        int limit
    ) {
        String sql = """
            SELECT
                u.user_id AS staff_id,
                COALESCE(MAX(o.confirmed_by_name), u.full_name, u.username) AS staff_name,
                u.username,
                r.role_name,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS delivered_orders,
                COALESCE(SUM(CASE WHEN o.status = 'DELIVERED' THEN o.final_amount ELSE 0 END), 0) AS total_spent
            FROM users u
            LEFT JOIN roles r ON r.role_id = u.role_id
            JOIN orders o ON o.confirmed_by_user_id = u.user_id
            WHERE o.created_at >= :from AND o.created_at < :until
            GROUP BY u.user_id, u.full_name, u.username, r.role_name
            HAVING delivered_orders > 0 OR total_spent > 0
            ORDER BY total_spent DESC, delivered_orders DESC, u.user_id
            LIMIT :limit
            """;
        return jdbc.query(
            sql,
            range(from, until).addValue("limit", Math.max(limit, 1)),
            (rs, n) -> new StaffPeriodSummary(
                rs.getLong("staff_id"),
                rs.getString("staff_name"),
                rs.getString("username"),
                rs.getString("role_name"),
                rs.getLong("delivered_orders"),
                money(rs, "total_spent")
            )
        );
    }
}
