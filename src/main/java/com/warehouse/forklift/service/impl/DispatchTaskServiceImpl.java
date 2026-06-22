package com.warehouse.forklift.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.forklift.dto.DispatchTaskCreateDTO;
import com.warehouse.forklift.dto.ForkliftRecommendDTO;
import com.warehouse.forklift.entity.DispatchTask;
import com.warehouse.forklift.entity.Forklift;
import com.warehouse.forklift.mapper.DispatchTaskMapper;
import com.warehouse.forklift.service.DispatchTaskService;
import com.warehouse.forklift.service.ForkliftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DispatchTaskServiceImpl extends ServiceImpl<DispatchTaskMapper, DispatchTask>
        implements DispatchTaskService {

    @Autowired
    private ForkliftService forkliftService;

    @Override
    @Transactional
    public DispatchTask createTask(DispatchTaskCreateDTO dto) {
        DispatchTask task = new DispatchTask();
        task.setTaskCode(generateTaskCode());
        task.setFromLocation(dto.getFromLocation());
        task.setToLocation(dto.getToLocation());
        task.setCargoDescription(dto.getCargoDescription());
        task.setCargoWeightKg(dto.getCargoWeightKg());
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : "NORMAL");
        task.setStatus("PENDING");
        task.setRemark(dto.getRemark());
        task.setCreateBy(dto.getCreateBy());

        List<ForkliftRecommendDTO> recommendations = recommendForklifts(
                dto.getCargoWeightKg(), getDouble(dto.getFromX()), getDouble(dto.getFromY()));
        task.setRecommendedForklifts(JSON.toJSONString(recommendations));

        save(task);
        return task;
    }

    private Double getDouble(BigDecimal val) {
        return val != null ? val.doubleValue() : null;
    }

    @Override
    public List<ForkliftRecommendDTO> recommendForklifts(Integer cargoWeightKg, Double fromX, Double fromY) {
        List<Forklift> idleForklifts = forkliftService.listByStatus("IDLE");
        List<ForkliftRecommendDTO> recommendations = new ArrayList<>();

        for (Forklift f : idleForklifts) {
            ForkliftRecommendDTO rec = new ForkliftRecommendDTO();
            rec.setForkliftId(f.getId());
            rec.setVehicleCode(f.getVehicleCode());
            rec.setModel(f.getModel());
            rec.setLoadCapacityKg(f.getLoadCapacityKg());
            rec.setCurrentLocation(f.getCurrentLocation());

            int score = 100;
            StringBuilder reason = new StringBuilder();

            if (cargoWeightKg != null && f.getLoadCapacityKg() < cargoWeightKg) {
                continue;
            }

            if (cargoWeightKg != null) {
                int surplus = f.getLoadCapacityKg() - cargoWeightKg;
                if (surplus < 500) {
                    score -= 5;
                } else if (surplus > 3000) {
                    score -= 15;
                }
                reason.append("载重匹配;");
            }

            if (fromX != null && fromY != null && f.getCurrentLocationX() != null && f.getCurrentLocationY() != null) {
                double dx = fromX - f.getCurrentLocationX().doubleValue();
                double dy = fromY - f.getCurrentLocationY().doubleValue();
                double distance = Math.sqrt(dx * dx + dy * dy);
                rec.setDistance(BigDecimal.valueOf(distance));
                score -= (int) (distance * 1000);
                reason.append("距离").append(String.format("%.2f", distance * 111)).append("km;");
            } else {
                reason.append("位置未知;");
            }

            if ("ELECTRIC".equals(f.getFuelType()) && f.getBatteryLevel() != null) {
                if (f.getBatteryLevel() < 30) {
                    score -= 30;
                    reason.append("电量低(").append(f.getBatteryLevel()).append("%);");
                } else if (f.getBatteryLevel() < 60) {
                    score -= 10;
                    reason.append("电量一般(").append(f.getBatteryLevel()).append("%);");
                } else {
                    reason.append("电量充足(").append(f.getBatteryLevel()).append("%);");
                }
            } else if ("FUEL".equals(f.getFuelType()) && f.getFuelLevel() != null) {
                if (f.getFuelLevel() < 30) {
                    score -= 25;
                    reason.append("油量低(").append(f.getFuelLevel()).append("%);");
                } else {
                    reason.append("油量充足(").append(f.getFuelLevel()).append("%);");
                }
            }

            if (f.getNextMaintenanceMileageKm() != null && f.getTotalMileageKm() != null) {
                BigDecimal remain = f.getNextMaintenanceMileageKm().subtract(f.getTotalMileageKm());
                if (remain.doubleValue() < 50) {
                    score -= 20;
                    reason.append("即将到达保养里程;");
                }
            }

            rec.setScore(Math.max(score, 0));
            rec.setReason(reason.toString());
            recommendations.add(rec);
        }

        recommendations.sort((a, b) -> b.getScore() - a.getScore());
        return recommendations.stream().limit(5).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void acceptTask(Long taskId, Long driverId, Long forkliftId) {
        DispatchTask task = getById(taskId);
        if (task == null || !"PENDING".equals(task.getStatus())) {
            throw new RuntimeException("任务不存在或状态不可接单");
        }
        task.setDriverId(driverId);
        task.setForkliftId(forkliftId);
        task.setStatus("ACCEPTED");
        task.setAcceptTime(LocalDateTime.now());
        updateById(task);

        forkliftService.updateStatus(forkliftId, "WORKING");
    }

    @Override
    @Transactional
    public void startTask(Long taskId) {
        DispatchTask task = getById(taskId);
        if (task == null || !"ACCEPTED".equals(task.getStatus())) {
            throw new RuntimeException("任务不存在或状态不允许开始");
        }
        task.setStatus("IN_PROGRESS");
        task.setStartTime(LocalDateTime.now());
        updateById(task);
    }

    @Override
    @Transactional
    public void completeTask(Long taskId) {
        DispatchTask task = getById(taskId);
        if (task == null || !"IN_PROGRESS".equals(task.getStatus())) {
            throw new RuntimeException("任务不存在或状态不允许完成");
        }
        task.setStatus("COMPLETED");
        task.setCompleteTime(LocalDateTime.now());
        updateById(task);

        if (task.getForkliftId() != null) {
            forkliftService.updateStatus(task.getForkliftId(), "IDLE");
        }
    }

    @Override
    @Transactional
    public void cancelTask(Long taskId) {
        DispatchTask task = getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if ("COMPLETED".equals(task.getStatus())) {
            throw new RuntimeException("已完成的任务无法取消");
        }
        String prevStatus = task.getStatus();
        task.setStatus("CANCELLED");
        updateById(task);

        if (("IN_PROGRESS".equals(prevStatus) || "ACCEPTED".equals(prevStatus)) && task.getForkliftId() != null) {
            forkliftService.updateStatus(task.getForkliftId(), "IDLE");
        }
    }

    @Override
    public Page<DispatchTask> pageByStatus(int pageNum, int pageSize, String status) {
        Page<DispatchTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DispatchTask> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(DispatchTask::getStatus, status);
        }
        wrapper.orderByDesc(DispatchTask::getCreateTime);
        return page(page, wrapper);
    }

    private String generateTaskCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = count(new LambdaQueryWrapper<DispatchTask>()
                .likeRight(DispatchTask::getTaskCode, "TASK-" + date));
        return String.format("TASK-%s-%03d", date, count + 1);
    }
}
