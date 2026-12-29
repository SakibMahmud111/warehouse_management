package com.waremanager;

import static org.junit.jupiter.api.Assertions.*;

import com.waremanager.service.AbcClassifier;
import com.waremanager.service.RouteOptimizer;
import com.waremanager.service.RouteOptimizer.Stop;
import java.util.*;
import org.junit.jupiter.api.Test;

class PickingLogicTests {
    @Test
    void abcUsesShareOfPicks() {
        var result = AbcClassifier.classify(Map.of(1L, 80, 2L, 15, 3L, 5, 4L, 0));
        assertEquals("A", result.get(1L));
        assertEquals("B", result.get(2L));
        assertEquals("C", result.get(3L));
        assertEquals("C", result.get(4L));
    }

    @Test
    void routeVisitsEveryBinOnceAndIsNotLonger() {
        var input = List.of(new Stop("D5", 4, 5), new Stop("A1", 1, 1), new Stop("D4", 4, 4), new Stop("A2", 1, 2));
        var route = RouteOptimizer.optimize(input);
        assertEquals(new HashSet<>(input), new HashSet<>(route));
        assertEquals(input.size(), route.size());
        assertTrue(RouteOptimizer.length(route) <= RouteOptimizer.length(input));
    }

    @Test
    void emptyRouteIsZero() {
        assertEquals(0, RouteOptimizer.length(RouteOptimizer.optimize(List.of())));
    }
}