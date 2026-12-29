package com.waremanager.controller;

import com.waremanager.service.SlottingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SlottingController {
    private final SlottingService slotting;
    public SlottingController(SlottingService slotting) { this.slotting = slotting; }

    @GetMapping("/slotting")
    public String page(Model model) {
        model.addAttribute("moves", slotting.suggestions());
        model.addAttribute("tasks", slotting.openTasks());
        return "slotting";
    }

    @PostMapping("/slotting/approve")
    public String approve(@RequestParam Long batchId, @RequestParam String toBin, RedirectAttributes flash) {
        try {
            slotting.approve(batchId, toBin);
            flash.addFlashAttribute("message", "Relocation task created.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/slotting";
    }

    @PostMapping("/slotting/tasks/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            slotting.complete(id);
            flash.addFlashAttribute("message", "Batch moved.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/slotting";
    }
}