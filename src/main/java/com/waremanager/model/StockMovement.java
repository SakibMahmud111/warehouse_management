package com.waremanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
public class StockMovement {
    public enum Type { RECEIPT, STORAGE, MOVE, RESERVED, UNRESERVED, PICKED, HOLD, RELEASE, DISCARD }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Batch batch;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Type type;
    private int quantity;
    @Column(length = 500)
    private String detail;
    private LocalDateTime occurredAt = LocalDateTime.now();

    protected StockMovement() {}
    public StockMovement(Batch batch, Type type, int quantity, String detail) {
        this.batch = batch;
        this.type = type;
        this.quantity = quantity;
        this.detail = detail;
    }
    public Type getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getDetail() { return detail; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}