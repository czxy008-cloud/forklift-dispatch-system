package com.warehouse.forklift.config;

import com.warehouse.forklift.service.MaintenanceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceCheckScheduler {

    @Autowired
    private MaintenanceOrderService maintenanceOrderService;

    @Scheduled(fixedRate = 300000)
    public void checkMaintenanceTrigger() {
        maintenanceOrderService.checkAndTriggerMaintenance();
    }
}
