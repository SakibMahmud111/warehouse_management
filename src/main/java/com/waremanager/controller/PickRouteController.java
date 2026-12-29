package com.waremanager.controller;

import com.waremanager.model.SalesOrder;
import com.waremanager.service.PickRouteService;
import com.waremanager.service.ReservationService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PickRouteController {
    private final PickRouteService routes;
    private final ReservationService orders;

    public PickRouteController(PickRouteService routes, ReservationService orders) {
        this.routes = routes;
        this.orders = orders;
    }

    @GetMapping("/pick-route")
    public String page(@RequestParam(required = false) List<Long> orderId, Model model) {
        model.addAttribute("orders", orders.orders().stream()
                .filter(o -> o.getStatus() == SalesOrder.Status.CONFIRMED).toList());
        if (orderId != null) {
            var route = routes.route(orderId);
            model.addAttribute("route", route);
            // SVG line: one grid step = 60px, starting and ending at dispatch (30,30)
            model.addAttribute("points", "30,30 " + route.stops().stream()
                    .map(s -> (30 + s.x() * 60) + "," + (30 + s.y() * 60))
                    .collect(Collectors.joining(" ")) + " 30,30");
        }
        return "pick-route";
    }
}