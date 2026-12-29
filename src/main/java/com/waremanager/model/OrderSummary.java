package com.waremanager.model;

import java.time.LocalDateTime;

/** Per-order unit totals for the sales orders overview. */
public record OrderSummary(Long id, String customerName, int priority,
                           SalesOrder.Status status, LocalDateTime createdAt,
                           long ordered, long reserved, long backordered) {}
