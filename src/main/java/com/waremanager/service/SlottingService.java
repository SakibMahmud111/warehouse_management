package com.waremanager.service;

import com.waremanager.model.*;
import com.waremanager.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.waremanager.model.StockMovement;


/** F9: fast-moving stock goes to the bins nearest dispatch. One batch per bin. */
@Service
public class SlottingService {
    public record Move(Long batchId, String batchNumber, String product, String abc, String from, String to) {}

    private final StorageBinRepository bins;
    private final RelocationTaskRepository tasks;
    private final BatchRepository batches;
    private final ShipmentRepository shipments;
    private final StockService stock;


    public SlottingService(StorageBinRepository bins, RelocationTaskRepository tasks,
            BatchRepository batches, ShipmentRepository shipments, StockService stock) {
        this.bins = bins;
        this.tasks = tasks;
        this.batches = batches;
        this.shipments = shipments;
        this.stock = stock;
    }

    @Transactional
    public void seedBins() {
        if (bins.count() > 0) return;
        for (int aisle = 1; aisle <= 4; aisle++)
            for (int rack = 1; rack <= 5; rack++)
                bins.save(new StorageBin("" + (char) ('A' + aisle - 1) + rack, aisle, rack, false));
        for (int rack = 1; rack <= 4; rack++)
            bins.save(new StorageBin("COLD-" + rack, 5, rack, true));
    }

    @Transactional(readOnly = true)
    public List<RelocationTask> openTasks() { return tasks.findByDoneFalseOrderByIdAsc(); }

    @Transactional(readOnly = true)
    public List<Move> suggestions() {
        Map<Long, Integer> picks = new HashMap<>();
        shipments.findAll().forEach(s -> picks.merge(s.getOrderLine().getProduct().getId(), 1, Integer::sum));
        Map<Long, String> abc = AbcClassifier.classify(picks);

        Set<String> taken = new HashSet<>();   // bins that cannot receive stock
        Set<Long> pending = new HashSet<>();   // batches already being moved
        for (RelocationTask t : openTasks()) {
            pending.add(t.getBatch().getId());
            taken.add(t.getFromBin().toUpperCase());
            taken.add(t.getToBin().toUpperCase());
        }
        List<Batch> movable = new ArrayList<>();
        for (Batch b : batches.findAll()) {
            if (b.getQuantity() == 0 || pending.contains(b.getId())) continue;
            if (b.isHeld()) taken.add(b.getBinCode().toUpperCase()); // held stock stays put
            else movable.add(b);
        }
        movable.sort(Comparator.comparing((Batch b) -> abc.getOrDefault(b.getProduct().getId(), "C"))
                .thenComparing(Batch::getId));

        List<StorageBin> byDistance = bins.findAll().stream()
                .sorted(Comparator.comparingInt(StorageBin::getDistance).thenComparing(StorageBin::getCode)).toList();
        List<Move> moves = new ArrayList<>();
        for (Batch b : movable) {
            Product p = b.getProduct();
            boolean cold = p.getMinTemperatureC() != null || p.getMaxTemperatureC() != null;
            List<StorageBin> free = byDistance.stream()
                    .filter(x -> x.isTemperatureControlled() == cold && !taken.contains(x.getCode())).toList();
            if (free.isEmpty()) continue;
            StorageBin target = free.get(0);
            for (StorageBin x : free)   // stay put if the current bin is equally close
                if (x.getCode().equalsIgnoreCase(b.getBinCode()) && x.getDistance() <= target.getDistance()) target = x;
            taken.add(target.getCode());
            if (!target.getCode().equalsIgnoreCase(b.getBinCode()))
                moves.add(new Move(b.getId(), b.getBatchNumber(), p.getName(),
                        abc.getOrDefault(p.getId(), "C"), b.getBinCode(), target.getCode()));
        }
        return moves;
    }

    @Transactional
    public void approve(Long batchId, String toBin) {
        boolean valid = suggestions().stream().anyMatch(m -> m.batchId().equals(batchId) && m.to().equals(toBin));
        if (!valid) throw new IllegalArgumentException("Suggestion is out of date; reload the page");
        tasks.save(new RelocationTask(batches.findById(batchId).orElseThrow(), toBin));
    }

    @Transactional
    public void complete(Long taskId) {
        RelocationTask t = tasks.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        if (t.isDone()) throw new IllegalArgumentException("Task already completed");
        stock.log(t.getBatch(), StockMovement.Type.MOVE, t.getBatch().getQuantity(),
                t.getFromBin() + " to " + t.getToBin());
        t.getBatch().setBinCode(t.getToBin());
        t.setDone(true);
    }

}