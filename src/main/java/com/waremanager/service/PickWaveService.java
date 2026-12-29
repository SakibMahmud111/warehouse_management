package com.waremanager.service;

import com.waremanager.model.*;
import com.waremanager.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** F11: pick several confirmed orders in one walk, one tote per order. */
@Service
public class PickWaveService {
    private final PickWaveRepository waves;
    private final PickTaskRepository tasks;
    private final ReservationService orders;

    public PickWaveService(PickWaveRepository waves, PickTaskRepository tasks, ReservationService orders) {
        this.waves = waves;
        this.tasks = tasks;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> waitingOrders() {
        return orders.orders().stream()
                .filter(o -> o.getStatus() == SalesOrder.Status.CONFIRMED && !inOpenWave(o.getId())).toList();
    }

    public boolean inOpenWave(Long orderId) {
        return tasks.existsByReservationOrderLineSalesOrderIdAndWaveDoneFalse(orderId);
    }

    public List<PickWave> openWaves() { return waves.findByDoneFalseOrderByIdAsc(); }

    public List<PickTask> tasks(Long waveId) { return tasks.findByWaveIdOrderByIdAsc(waveId); }

    @Transactional
    public Long create(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) throw new IllegalArgumentException("Select at least one order");
        PickWave wave = waves.save(new PickWave());
        int tote = 0;
        for (Long id : orderIds.stream().distinct().toList()) {
            if (orders.findOrder(id).getStatus() != SalesOrder.Status.CONFIRMED || inOpenWave(id))
                throw new IllegalArgumentException("Order " + id + " is not available for picking");
            tote++;
            for (Reservation r : orders.allocations(id))
                if (r.getStatus() == Reservation.Status.ACTIVE) tasks.save(new PickTask(wave, r, tote));
        }
        return wave.getId();
    }

    @Transactional
    public Long confirm(Long taskId) {
        PickTask t = tasks.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        if (t.getReservation().getStatus() != Reservation.Status.ACTIVE)
            throw new IllegalArgumentException("Stock was blocked or released; cancel this wave");
        t.setPicked(true);
        return t.getWave().getId();
    }

    /** All-or-nothing: ships every order only when every pick is confirmed. */
    @Transactional
    public void complete(Long waveId) {
        PickWave wave = waves.findById(waveId).orElseThrow(() -> new IllegalArgumentException("Wave not found"));
        List<PickTask> items = tasks(waveId);
        if (wave.isDone() || items.isEmpty()) throw new IllegalArgumentException("Wave is not open");
        if (items.stream().anyMatch(t -> !t.isPicked()))
            throw new IllegalArgumentException("Confirm all picks first");
        if (items.stream().anyMatch(t -> t.getReservation().getStatus() != Reservation.Status.ACTIVE))
            throw new IllegalArgumentException("Stock was blocked or released; cancel this wave");
        wave.setDone(true);
        items.stream().map(t -> t.getReservation().getOrderLine().getSalesOrder().getId())
                .distinct().forEach(orders::ship);
    }

    @Transactional
    public void cancel(Long waveId) {
        PickWave wave = waves.findById(waveId).orElseThrow(() -> new IllegalArgumentException("Wave not found"));
        if (wave.isDone()) throw new IllegalArgumentException("A completed wave cannot be cancelled");
        tasks.deleteAll(tasks(waveId));
        waves.delete(wave);
    }
}