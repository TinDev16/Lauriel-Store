package com.lauriel.store.repository;

import com.lauriel.store.entity.Order;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrderRepository
    extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order>
{
    long countByStatus(com.lauriel.store.entity.enums.OrderStatus status);

    long countByCustomer_CustomerIdAndStatus(
        Long customerId,
        com.lauriel.store.entity.enums.OrderStatus status
    );

    @Query(
        "select coalesce(sum(o.finalAmount), 0) from Order o where o.customer.customerId = :customerId and o.status = :status"
    )
    java.math.BigDecimal sumFinalAmountByCustomerIdAndStatus(
        @Param("customerId") Long customerId,
        @Param("status") com.lauriel.store.entity.enums.OrderStatus status
    );

    @Query(
        "select count(o) from Order o where o.customer.customerId = :customerId and o.voucher.voucherId = :voucherId and o.status not in :excludedStatuses"
    )
    long countVoucherUsageByCustomer(
        @Param("customerId") Long customerId,
        @Param("voucherId") Long voucherId,
        @Param("excludedStatuses") java.util.Collection<com.lauriel.store.entity.enums.OrderStatus> excludedStatuses
    );

    @Query(
        "select coalesce(sum(o.finalAmount), 0) from Order o where o.status = :status"
    )
    java.math.BigDecimal sumFinalAmountByStatus(
        @Param("status") com.lauriel.store.entity.enums.OrderStatus status
    );

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
        java.time.LocalDateTime from,
        java.time.LocalDateTime to
    );

    @Override
    @EntityGraph(attributePaths = { "customer", "voucher" })
    Optional<Order> findById(Long orderId);

    @EntityGraph(attributePaths = { "customer", "voucher" })
    Optional<Order> findByOrderIdAndCustomer_CustomerId(
        Long orderId,
        Long customerId
    );

    @EntityGraph(attributePaths = { "customer" })
    Page<Order> findByCustomer_CustomerId(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = { "customer" })
    Page<Order> findByCustomer_CustomerIdAndStatus(
        Long customerId,
        com.lauriel.store.entity.enums.OrderStatus status,
        Pageable pageable
    );

    @Override
    @EntityGraph(attributePaths = { "customer" })
    Page<Order> findAll(Specification<Order> filter, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = { "customer" })
    java.util.List<Order> findAll(
        Specification<Order> filter,
        Sort sort
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderId = :orderId")
    Optional<Order> findByIdForUpdate(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "select o from Order o where o.orderId = :orderId and o.customer.customerId = :customerId"
    )
    Optional<Order> findOwnedByIdForUpdate(Long orderId, Long customerId);
}
