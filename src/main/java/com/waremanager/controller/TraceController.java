package com.waremanager.controller;

import com.waremanager.service.TraceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TraceController {
    private final TraceService traces;
    public TraceController(TraceService traces) { this.traces = traces; }

    @GetMapping("/batch-trace")
    public String page(@RequestParam(required = false) String batchNumber, Model model) {
        if (batchNumber != null && !batchNumber.isBlank()) {
            traces.trace(batchNumber).ifPresentOrElse(
                    t -> model.addAttribute("trace", t),
                    () -> model.addAttribute("error", "No batch with that number"));
        }
        return "batch-trace";
    }
}