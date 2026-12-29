package com.waremanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "allocation_skips")
public class AllocationSkip {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private SalesOrderLine orderLine;
    @ManyToOne(optional = false)
    private Batch batch;
    private String reason;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected AllocationSkip() {}
    public AllocationSkip(SalesOrderLine orderLine, Batch batch, String reason) {
        this.orderLine = orderLine;
        this.batch = batch;
        this.reason = reason;
    }
    public Batch getBatch() { return batch; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}