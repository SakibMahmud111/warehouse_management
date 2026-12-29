package com.waremanager;

import static org.junit.jupiter.api.Assertions.*;

import com.waremanager.model.*;
import com.waremanager.repository.ProductRepository;
import com.waremanager.service.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BatchTraceTests {
    @Autowired ProductRepository products;
    @Autowired StockService stock;
    @Autowired ReservationService orders;
    @Autowired TraceService traces;

    @Test
    void timelineRunsFromReceiptToShipment() {
        Product p = new Product();
        p.setName("Trace test");
        p.setSku("TRACE-1");
        p.setQuantity(0);
        p = products.saveAndFlush(p);
        stock.receiveBatch(p.getId(), "TR-001", "A1", LocalDate.now().plusYears(1), 10);
        SalesOrder order = orders.newOrder("Trace customer", 1);
        orders.addLine(order.getId(), p.getId(), 4, 0);
        orders.confirm(order.getId());
        orders.ship(order.getId());

        var trace = traces.trace("tr-001").orElseThrow();   // search ignores case
        assertEquals(List.of("RECEIPT", "STORAGE", "RESERVED", "PICKED", "SHIPPED"),
                trace.events().stream().map(TraceService.Event::stage).toList());
        assertEquals("Trace customer", trace.shipments().get(0).getOrderLine().getSalesOrder().getCustomerName());
    }

    @Test
    void unknownBatchIsEmpty() {
        assertTrue(traces.trace("NOPE").isEmpty());
    }
}