package com.waremanager.controller;

import com.waremanager.service.PickWaveService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PickWaveController {
    private final PickWaveService picking;
    public PickWaveController(PickWaveService picking) { this.picking = picking; }

    @GetMapping("/pick-waves")
    public String page(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("orders", picking.waitingOrders());
        model.addAttribute("waves", picking.openWaves());
        if (id != null) {
            model.addAttribute("waveId", id);
            var tasks = picking.tasks(id);
            model.addAttribute("tasks", tasks);
            model.addAttribute("orderIds", tasks.stream()
                    .map(t -> t.getReservation().getOrderLine().getSalesOrder().getId()).distinct().toList());
        }
        return "pick-waves";
    }

    @PostMapping("/pick-waves")
    public String create(@RequestParam(required = false) List<Long> orderId, RedirectAttributes flash) {
        try {
            return "redirect:/pick-waves?id=" + picking.create(orderId);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/pick-waves";
        }
    }

    @PostMapping("/pick-waves/tasks/{taskId}")
    public String confirm(@PathVariable Long taskId, @RequestParam Long waveId, RedirectAttributes flash) {
        try {
            picking.confirm(taskId);
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/pick-waves?id=" + waveId;
    }

    @PostMapping("/pick-waves/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            picking.complete(id);
            flash.addFlashAttribute("message", "Wave completed and orders shipped.");
            return "redirect:/pick-waves";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/pick-waves?id=" + id;
        }
    }

    @PostMapping("/pick-waves/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes flash) {
        try {
            picking.cancel(id);
            flash.addFlashAttribute("message", "Wave cancelled.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/pick-waves";
    }
}