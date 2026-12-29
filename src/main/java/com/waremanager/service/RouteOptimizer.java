package com.waremanager.service;

import java.util.*;

/** Nearest neighbour, then 2-opt. Walks start and end at dispatch (0,0), Manhattan distance. */
public final class RouteOptimizer {
    public record Stop(String code, int x, int y) {}
    private RouteOptimizer() {}

    public static int length(List<Stop> path) {
        int total = 0, x = 0, y = 0;
        for (Stop s : path) {
            total += Math.abs(s.x() - x) + Math.abs(s.y() - y);
            x = s.x();
            y = s.y();
        }
        return total + x + y;
    }

    public static List<Stop> optimize(List<Stop> stops) {
        List<Stop> left = new ArrayList<>(stops);
        List<Stop> path = new ArrayList<>();
        int x = 0, y = 0;
        while (!left.isEmpty()) {
            int cx = x, cy = y;
            Stop next = Collections.min(left,
                    Comparator.comparingInt(s -> Math.abs(s.x() - cx) + Math.abs(s.y() - cy)));
            left.remove(next);
            path.add(next);
            x = next.x();
            y = next.y();
        }
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 0; i < path.size() - 1; i++)
                for (int j = i + 1; j < path.size(); j++) {
                    int before = length(path);
                    Collections.reverse(path.subList(i, j + 1));
                    if (length(path) < before) improved = true;
                    else Collections.reverse(path.subList(i, j + 1)); // undo
                }
        }
        return length(path) <= length(stops) ? path : new ArrayList<>(stops);
    }
}