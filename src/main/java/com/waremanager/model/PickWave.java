package com.waremanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pick_waves")
public class PickWave {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private boolean done;

    public Long getId() { return id; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}