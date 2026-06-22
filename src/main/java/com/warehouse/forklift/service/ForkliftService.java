package com.warehouse.forklift.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.warehouse.forklift.dto.DashboardStatsDTO;
import com.warehouse.forklift.entity.Forklift;

import java.util.List;

public interface ForkliftService extends IService<Forklift> {

    List<Forklift> listByStatus(String workStatus);

    Forklift getByQrCode(String qrCode);

    DashboardStatsDTO getDashboardStats();

    void updateLocation(Long id, String location, Double x, Double y);

    void updateStatus(Long id, String workStatus);

    void updateEnergy(Long id, Integer batteryLevel, Integer fuelLevel);

    void updateMileage(Long id, Double addedKm, Double addedHours);

    List<Forklift> getMaintenanceOverdue();
}
