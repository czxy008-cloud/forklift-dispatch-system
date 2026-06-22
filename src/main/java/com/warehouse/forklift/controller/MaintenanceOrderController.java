package com.warehouse.forklift.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.forklift.common.Result;
import com.warehouse.forklift.dto.MaintenanceCompleteDTO;
import com.warehouse.forklift.entity.MaintenanceOrder;
import com.warehouse.forklift.service.MaintenanceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceOrderController {

    @Autowired
    private MaintenanceOrderService maintenanceOrderService;

    @PostMapping("/create")
    public Result<MaintenanceOrder> createOrder(
            @RequestParam Long forkliftId,
            @RequestParam String maintenanceType,
            @RequestParam String triggerReason,
            @RequestParam(required = false) String description) {
        return Result.success(maintenanceOrderService.createOrder(forkliftId, maintenanceType, triggerReason, description));
    }

    @PutMapping("/complete")
    public Result<Void> completeOrder(@RequestBody MaintenanceCompleteDTO dto) {
        maintenanceOrderService.completeOrder(dto);
        return Result.success();
    }

    @PutMapping("/{id}/start")
    public Result<Void> startOrder(@PathVariable Long id) {
        MaintenanceOrder order = maintenanceOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        order.setStatus("IN_PROGRESS");
        maintenanceOrderService.updateById(order);
        return Result.success();
    }

    @GetMapping("/pending")
    public Result<List<MaintenanceOrder>> getPendingOrders() {
        return Result.success(maintenanceOrderService.getPendingOrders());
    }

    @GetMapping("/page")
    public Result<Page<MaintenanceOrder>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return Result.success(maintenanceOrderService.pageByStatus(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<MaintenanceOrder> getById(@PathVariable Long id) {
        return Result.success(maintenanceOrderService.getById(id));
    }

    @PostMapping("/check-trigger")
    public Result<Void> checkAndTrigger() {
        maintenanceOrderService.checkAndTriggerMaintenance();
        return Result.success();
    }

    @PutMapping("/{id}/before-photos")
    public Result<Void> uploadBeforePhotos(@PathVariable Long id, @RequestParam String beforePhotos) {
        MaintenanceOrder order = maintenanceOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        order.setBeforePhotos(beforePhotos);
        maintenanceOrderService.updateById(order);
        return Result.success();
    }
}
