package com.waremanager.repository;
import com.waremanager.model.OrderSummary;
import com.waremanager.model.SalesOrder;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    List<SalesOrder> findAllByOrderByCreatedAtAscIdAsc();

    @Query("""
        select new com.waremanager.model.OrderSummary(
            o.id, o.customerName, o.priority, o.status, o.createdAt,
            coalesce(sum(l.quantity), 0L),
            coalesce(sum(l.reservedQuantity), 0L),
            coalesce(sum(l.backorderedQuantity), 0L))
        from SalesOrder o left join SalesOrderLine l on l.salesOrder = o
        group by o.id, o.customerName, o.priority, o.status, o.createdAt
        order by o.createdAt, o.id
        """)
    List<OrderSummary> findOrderSummaries();
}
