package com.waremanager.model;

import jakarta.persistence.*;

/** A bin on the warehouse grid. Dispatch is at (0,0). */
@Entity
@Table(name = "storage_bins")
public class StorageBin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String code;
    private int aisle;
    private int rack;
    private boolean temperatureControlled;

    protected StorageBin() {}
    public StorageBin(String code, int aisle, int rack, boolean temperatureControlled) {
        this.code = code;
        this.aisle = aisle;
        this.rack = rack;
        this.temperatureControlled = temperatureControlled;
    }
    public String getCode() { return code; }
    public int getAisle() { return aisle; }
    public int getRack() { return rack; }
    public boolean isTemperatureControlled() { return temperatureControlled; }
    public int getDistance() { return aisle + rack; }
}