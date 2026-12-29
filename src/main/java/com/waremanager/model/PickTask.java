package com.waremanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pick_tasks")
public class PickTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private PickWave wave;
    @ManyToOne(optional = false)
    private Reservation reservation;
    private int tote;
    private boolean picked;

    protected PickTask() {}
    public PickTask(PickWave wave, Reservation reservation, int tote) {
        this.wave = wave;
        this.reservation = reservation;
        this.tote = tote;
    }
    public Long getId() { return id; }
    public PickWave getWave() { return wave; }
    public Reservation getReservation() { return reservation; }
    public int getTote() { return tote; }
    public boolean isPicked() { return picked; }
    public void setPicked(boolean picked) { this.picked = picked; }
}