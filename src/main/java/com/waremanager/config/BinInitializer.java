package com.waremanager.config;

import com.waremanager.service.SlottingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BinInitializer implements CommandLineRunner {
    private final SlottingService slotting;
    public BinInitializer(SlottingService slotting) { this.slotting = slotting; }
    @Override public void run(String... args) { slotting.seedBins(); }
}