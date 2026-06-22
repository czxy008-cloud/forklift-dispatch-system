package com.warehouse.forklift.controller;

import com.warehouse.forklift.common.Result;
import com.warehouse.forklift.entity.Driver;
import com.warehouse.forklift.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping("/list")
    public Result<List<Driver>> list() {
        return Result.success(driverService.list());
    }

    @GetMapping("/{id}")
    public Result<Driver> getById(@PathVariable Long id) {
        return Result.success(driverService.getById(id));
    }

    @GetMapping("/available")
    public Result<List<Driver>> getAvailable() {
        return Result.success(driverService.getAvailableDrivers());
    }

    @GetMapping("/status/{status}")
    public Result<List<Driver>> listByStatus(@PathVariable String status) {
        return Result.success(driverService.listByStatus(status));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Driver driver) {
        return Result.success(driverService.save(driver));
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Driver driver) {
        return Result.success(driverService.updateById(driver));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(driverService.removeById(id));
    }
}
