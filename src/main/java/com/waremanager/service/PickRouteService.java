package com.waremanager.service;

import com.waremanager.model.*;
import com.waremanager.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** F10: turns the reserved bins of the chosen orders into a walking route. */
@Service
public class PickRouteService {
    public record Route(List<RouteOptimizer.Stop> stops, int distance, int saved, Set<String> unmapped) {}

    private final ReservationRepository reservations;
    private final StorageBinRepository bins;

    public PickRouteService(ReservationRepository reservations, StorageBinRepository bins) {
        this.reservations = reservations;
        this.bins = bins;
    }

    @Transactional(readOnly = true)
    public Route route(List<Long> orderIds) {
        Map<String, StorageBin> known = new HashMap<>();
        bins.findAll().forEach(b -> known.put(b.getCode(), b));
        Map<String, RouteOptimizer.Stop> stops = new LinkedHashMap<>();   // each bin once
        Set<String> unmapped = new TreeSet<>();
        for (Long id : orderIds) {
            for (Reservation r : reservations.findByOrderLineSalesOrderIdOrderByIdAsc(id)) {
                if (r.getStatus() != Reservation.Status.ACTIVE) continue;
                if (r.getBatch() == null) {
                    unmapped.add(r.getOrderLine().getProduct().getName() + " (unbatched)");
                    continue;
                }
                String code = r.getBatch().getBinCode().toUpperCase();
                StorageBin bin = known.get(code);
                if (bin == null) unmapped.add(code);
                else stops.put(code, new RouteOptimizer.Stop(code, bin.getAisle(), bin.getRack()));
            }
        }
        List<RouteOptimizer.Stop> original = new ArrayList<>(stops.values());
        List<RouteOptimizer.Stop> best = RouteOptimizer.optimize(original);
        int distance = RouteOptimizer.length(best);
        return new Route(best, distance, RouteOptimizer.length(original) - distance, unmapped);
    }
}