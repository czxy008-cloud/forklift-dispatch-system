package com.warehouse.forklift.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.forklift.dto.MaintenanceCompleteDTO;
import com.warehouse.forklift.entity.Forklift;
import com.warehouse.forklift.entity.MaintenanceOrder;
import com.warehouse.forklift.mapper.MaintenanceOrderMapper;
import com.warehouse.forklift.service.ForkliftService;
import com.warehouse.forklift.service.MaintenanceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MaintenanceOrderServiceImpl extends ServiceImpl<MaintenanceOrderMapper, MaintenanceOrder>
        implements MaintenanceOrderService {

    @Autowired
    private ForkliftService forkliftService;

    @Override
    @Transactional
    public MaintenanceOrder createOrder(Long forkliftId, String maintenanceType, String triggerReason, String description) {
        Forklift forklift = forkliftService.getById(forkliftId);
        if (forklift == null) {
            throw new RuntimeException("叉车不存在");
        }

        MaintenanceOrder order = new MaintenanceOrder();
        order.setOrderCode(generateOrderCode());
        order.setForkliftId(forkliftId);
        order.setMaintenanceType(maintenanceType);
        order.setTriggerReason(triggerReason);
        order.setTriggerMileageKm(forklift.getTotalMileageKm());
        order.setTriggerRuntimeHours(forklift.getTotalRuntimeHours());
        order.setDescription(description);
        order.setStatus("PENDING");
        order.setMaintenanceDate(LocalDate.now());

        save(order);

        if (!"MAINTENANCE".equals(forklift.getWorkStatus())) {
            forkliftService.updateStatus(forkliftId, "MAINTENANCE");
        }

        return order;
    }

    @Override
    @Transactional
    public void completeOrder(MaintenanceCompleteDTO dto) {
        MaintenanceOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new RuntimeException("工单不存在");
        }
        if (!"IN_PROGRESS".equals(order.getStatus()) && !"PENDING_REVIEW".equals(order.getStatus())) {
            throw new RuntimeException("工单状态不允许结单");
        }

        if (isBlankJson(dto.getAfterPhotos())) {
            throw new RuntimeException("维修后照片为必填项，请上传维修后照片");
        }
        if (isBlankJson(dto.getReplacedParts())) {
            throw new RuntimeException("更换配件清单为必填项，请填写更换配件清单");
        }

        order.setAfterPhotos(dto.getAfterPhotos());
        order.setReplacedParts(dto.getReplacedParts());
        order.setCost(dto.getCost());
        order.setMaintenancePerson(dto.getMaintenancePerson());
        order.setStatus("COMPLETED");
        order.setCompleteTime(LocalDateTime.now());

        Forklift forklift = forkliftService.getById(order.getForkliftId());
        if (forklift != null) {
            BigDecimal nextMileage = forklift.getTotalMileageKm()
                    .add(forklift.getMaintenanceIntervalKm() != null ? forklift.getMaintenanceIntervalKm() : new BigDecimal("500"));
            BigDecimal nextHours = forklift.getTotalRuntimeHours()
                    .add(forklift.getMaintenanceIntervalHours() != null ? forklift.getMaintenanceIntervalHours() : new BigDecimal("200"));

            order.setNextMaintenanceMileageKm(nextMileage);
            order.setNextMaintenanceHours(nextHours);

            forklift.setNextMaintenanceMileageKm(nextMileage);
            forklift.setNextMaintenanceHours(nextHours);
            forklift.setLastMaintenanceDate(LocalDate.now());
            forklift.setWorkStatus("IDLE");
            forkliftService.updateById(forklift);
        }

        updateById(order);
    }

    @Override
    public List<MaintenanceOrder> getPendingOrders() {
        return list(new LambdaQueryWrapper<MaintenanceOrder>()
                .in(MaintenanceOrder::getStatus, "PENDING", "IN_PROGRESS", "PENDING_REVIEW")
                .orderByAsc(MaintenanceOrder::getCreateTime));
    }

    @Override
    @Transactional
    public void checkAndTriggerMaintenance() {
        List<Forklift> forklifts = forkliftService.list(new LambdaQueryWrapper<Forklift>()
                .ne(Forklift::getWorkStatus, "MAINTENANCE"));

        for (Forklift f : forklifts) {
            boolean mileageTriggered = f.getNextMaintenanceMileageKm() != null
                    && f.getTotalMileageKm() != null
                    && f.getTotalMileageKm().compareTo(f.getNextMaintenanceMileageKm()) >= 0;

            boolean hoursTriggered = f.getNextMaintenanceHours() != null
                    && f.getTotalRuntimeHours() != null
                    && f.getTotalRuntimeHours().compareTo(f.getNextMaintenanceHours()) >= 0;

            if (mileageTriggered || hoursTriggered) {
                long existingPending = count(new LambdaQueryWrapper<MaintenanceOrder>()
                        .eq(MaintenanceOrder::getForkliftId, f.getId())
                        .in(MaintenanceOrder::getStatus, "PENDING", "IN_PROGRESS"));

                if (existingPending == 0) {
                    String triggerReason = mileageTriggered ? "MILEAGE" : "RUNTIME";
                    String desc = mileageTriggered
                            ? "已达到下次保养里程(" + f.getNextMaintenanceMileageKm() + "km)"
                            : "已达到下次保养运行时长(" + f.getNextMaintenanceHours() + "h)";
                    createOrder(f.getId(), "SCHEDULED", triggerReason, desc);
                }
            }
        }
    }

    @Override
    public Page<MaintenanceOrder> pageByStatus(int pageNum, int pageSize, String status) {
        Page<MaintenanceOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MaintenanceOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(MaintenanceOrder::getStatus, status);
        }
        wrapper.orderByDesc(MaintenanceOrder::getCreateTime);
        return page(page, wrapper);
    }

    private boolean isBlankJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return true;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            return arr == null || arr.isEmpty();
        } catch (Exception e) {
            return true;
        }
    }

    private String generateOrderCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = count(new LambdaQueryWrapper<MaintenanceOrder>()
                .likeRight(MaintenanceOrder::getOrderCode, "WO-" + date));
        return String.format("WO-%s-%03d", date, count + 1);
    }
}
