package com.warehouse.forklift.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.forklift.common.Result;
import com.warehouse.forklift.dto.DashboardStatsDTO;
import com.warehouse.forklift.entity.Forklift;
import com.warehouse.forklift.service.ForkliftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/forklift")
public class ForkliftController {

    @Autowired
    private ForkliftService forkliftService;

    @GetMapping("/list")
    public Result<List<Forklift>> list() {
        return Result.success(forkliftService.list());
    }

    @GetMapping("/page")
    public Result<Page<Forklift>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String workStatus) {
        if (workStatus != null && !workStatus.isEmpty()) {
            return Result.success(new Page<Forklift>().setRecords(forkliftService.listByStatus(workStatus)));
        }
        return Result.success(forkliftService.page(new Page<>(pageNum, pageSize)));
    }

    @GetMapping("/{id}")
    public Result<Forklift> getById(@PathVariable Long id) {
        return Result.success(forkliftService.getById(id));
    }

    @GetMapping("/qr/{qrCode}")
    public Result<Forklift> getByQrCode(@PathVariable String qrCode) {
        return Result.success(forkliftService.getByQrCode(qrCode));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Forklift forklift) {
        return Result.success(forkliftService.save(forklift));
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Forklift forklift) {
        return Result.success(forkliftService.updateById(forklift));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(forkliftService.removeById(id));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String workStatus) {
        forkliftService.updateStatus(id, workStatus);
        return Result.success();
    }

    @PutMapping("/{id}/location")
    public Result<Void> updateLocation(@PathVariable Long id,
                                       @RequestParam String location,
                                       @RequestParam(required = false) Double x,
                                       @RequestParam(required = false) Double y) {
        forkliftService.updateLocation(id, location, x, y);
        return Result.success();
    }

    @PutMapping("/{id}/energy")
    public Result<Void> updateEnergy(@PathVariable Long id,
                                     @RequestParam(required = false) Integer batteryLevel,
                                     @RequestParam(required = false) Integer fuelLevel) {
        forkliftService.updateEnergy(id, batteryLevel, fuelLevel);
        return Result.success();
    }

    @PutMapping("/{id}/mileage")
    public Result<Void> updateMileage(@PathVariable Long id,
                                      @RequestParam Double addedKm,
                                      @RequestParam Double addedHours) {
        forkliftService.updateMileage(id, addedKm, addedHours);
        return Result.success();
    }

    @GetMapping("/dashboard/stats")
    public Result<DashboardStatsDTO> getDashboardStats() {
        return Result.success(forkliftService.getDashboardStats());
    }

    @GetMapping("/maintenance-overdue")
    public Result<List<Forklift>> getMaintenanceOverdue() {
        return Result.success(forkliftService.getMaintenanceOverdue());
    }
}
