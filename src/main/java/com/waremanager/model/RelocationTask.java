package com.waremanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "relocation_tasks")
public class RelocationTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Batch batch;
    private String fromBin;
    private String toBin;
    private boolean done;

    protected RelocationTask() {}
    public RelocationTask(Batch batch, String toBin) {
        this.batch = batch;
        this.fromBin = batch.getBinCode();
        this.toBin = toBin;
    }
    public Long getId() { return id; }
    public Batch getBatch() { return batch; }
    public String getFromBin() { return fromBin; }
    public String getToBin() { return toBin; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}