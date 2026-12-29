package com.waremanager.service;

import com.waremanager.model.*;
import com.waremanager.repository.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** F13: one dated timeline for a batch. */
@Service
public class TraceService {
    public record Event(LocalDateTime at, String stage, String detail, int quantity) {}
    public record Trace(Batch batch, List<Event> events, List<Shipment> shipments, boolean receiptRecorded) {}

    private final BatchRepository batches;
    private final StockMovementRepository movements;
    private final ShipmentRepository shipments;

    public TraceService(BatchRepository batches, StockMovementRepository movements, ShipmentRepository shipments) {
        this.batches = batches;
        this.movements = movements;
        this.shipments = shipments;
    }

    @Transactional(readOnly = true)
    public Optional<Trace> trace(String batchNumber) {
        return batches.findByBatchNumberIgnoreCase(batchNumber.trim()).map(this::build);
    }

    private Trace build(Batch batch) {
        List<Event> events = new ArrayList<>();
        PurchaseOrder po = batch.getPurchaseOrder();
        if (po != null) {
            events.add(new Event(po.getOrderDate().atStartOfDay(), "ORDERED", "PO #" + po.getId(), po.getQuantity()));
        }
        boolean receipt = false;
        for (StockMovement m : movements.findByBatchIdOrderByOccurredAtAscIdAsc(batch.getId())) {
            if (m.getType() == StockMovement.Type.RECEIPT) receipt = true;
            events.add(new Event(m.getOccurredAt(), m.getType().name(), m.getDetail(), m.getQuantity()));
        }
        List<Shipment> sent = shipments.findByBatchIdOrderByShippedAtDesc(batch.getId());
        for (Shipment s : sent) {
            SalesOrder order = s.getOrderLine().getSalesOrder();
            events.add(new Event(s.getShippedAt(), "SHIPPED",
                    "Order #" + order.getId() + " to " + order.getCustomerName(), s.getQuantity()));
        }
        events.sort(Comparator.comparing(Event::at));   // stable: equal times keep insert order
        return new Trace(batch, events, sent, receipt);
    }
}