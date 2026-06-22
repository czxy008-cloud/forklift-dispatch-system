package com.warehouse.forklift.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.warehouse.forklift.dto.DispatchTaskCreateDTO;
import com.warehouse.forklift.dto.ForkliftRecommendDTO;
import com.warehouse.forklift.entity.DispatchTask;

import java.util.List;

public interface DispatchTaskService extends IService<DispatchTask> {

    DispatchTask createTask(DispatchTaskCreateDTO dto);

    List<ForkliftRecommendDTO> recommendForklifts(Integer cargoWeightKg, Double fromX, Double fromY);

    void acceptTask(Long taskId, Long driverId, Long forkliftId);

    void startTask(Long taskId);

    void completeTask(Long taskId);

    void cancelTask(Long taskId);

    Page<DispatchTask> pageByStatus(int pageNum, int pageSize, String status);
}
