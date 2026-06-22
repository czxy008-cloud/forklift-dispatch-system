package com.warehouse.forklift.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.warehouse.forklift.dto.MaintenanceCompleteDTO;
import com.warehouse.forklift.entity.MaintenanceOrder;

import java.util.List;

public interface MaintenanceOrderService extends IService<MaintenanceOrder> {

    MaintenanceOrder createOrder(Long forkliftId, String maintenanceType, String triggerReason, String description);

    void completeOrder(MaintenanceCompleteDTO dto);

    List<MaintenanceOrder> getPendingOrders();

    void checkAndTriggerMaintenance();

    Page<MaintenanceOrder> pageByStatus(int pageNum, int pageSize, String status);
}
