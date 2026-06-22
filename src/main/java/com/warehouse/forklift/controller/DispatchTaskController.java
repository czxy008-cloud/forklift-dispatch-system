package com.warehouse.forklift.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.forklift.common.Result;
import com.warehouse.forklift.dto.DispatchTaskCreateDTO;
import com.warehouse.forklift.dto.ForkliftRecommendDTO;
import com.warehouse.forklift.entity.DispatchTask;
import com.warehouse.forklift.service.DispatchTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchTaskController {

    @Autowired
    private DispatchTaskService dispatchTaskService;

    @PostMapping("/create")
    public Result<DispatchTask> createTask(@RequestBody DispatchTaskCreateDTO dto) {
        return Result.success(dispatchTaskService.createTask(dto));
    }

    @GetMapping("/recommend")
    public Result<List<ForkliftRecommendDTO>> recommendForklifts(
            @RequestParam(required = false) Integer cargoWeightKg,
            @RequestParam(required = false) Double fromX,
            @RequestParam(required = false) Double fromY) {
        return Result.success(dispatchTaskService.recommendForklifts(cargoWeightKg, fromX, fromY));
    }

    @PutMapping("/{taskId}/accept")
    public Result<Void> acceptTask(@PathVariable Long taskId,
                                   @RequestParam Long driverId,
                                   @RequestParam Long forkliftId) {
        dispatchTaskService.acceptTask(taskId, driverId, forkliftId);
        return Result.success();
    }

    @PutMapping("/{taskId}/start")
    public Result<Void> startTask(@PathVariable Long taskId) {
        dispatchTaskService.startTask(taskId);
        return Result.success();
    }

    @PutMapping("/{taskId}/complete")
    public Result<Void> completeTask(@PathVariable Long taskId) {
        dispatchTaskService.completeTask(taskId);
        return Result.success();
    }

    @PutMapping("/{taskId}/cancel")
    public Result<Void> cancelTask(@PathVariable Long taskId) {
        dispatchTaskService.cancelTask(taskId);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<Page<DispatchTask>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return Result.success(dispatchTaskService.pageByStatus(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<DispatchTask> getById(@PathVariable Long id) {
        return Result.success(dispatchTaskService.getById(id));
    }
}
