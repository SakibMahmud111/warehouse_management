package com.waremanager.service;

import java.util.*;

/** A = products making the first 80% of picks, B = next 15%, C = the rest. */
public final class AbcClassifier {
    private AbcClassifier() {}

    public static Map<Long, String> classify(Map<Long, Integer> picks) {
        int total = picks.values().stream().mapToInt(Integer::intValue).sum();
        Map<Long, String> result = new HashMap<>();
        int before = 0;
        for (var e : picks.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()).toList()) {
            double share = total == 0 ? 1 : (double) before / total;
            result.put(e.getKey(), e.getValue() == 0 ? "C" : share < 0.80 ? "A" : share < 0.95 ? "B" : "C");
            before += e.getValue();
        }
        return result;
    }
}