package com.warehouse.forklift.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.forklift.dto.DashboardStatsDTO;
import com.warehouse.forklift.entity.Forklift;
import com.warehouse.forklift.mapper.ForkliftMapper;
import com.warehouse.forklift.service.ForkliftService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ForkliftServiceImpl extends ServiceImpl<ForkliftMapper, Forklift> implements ForkliftService {

    @Override
    public List<Forklift> listByStatus(String workStatus) {
        return list(new LambdaQueryWrapper<Forklift>().eq(Forklift::getWorkStatus, workStatus));
    }

    @Override
    public Forklift getByQrCode(String qrCode) {
        return getOne(new LambdaQueryWrapper<Forklift>().eq(Forklift::getQrCode, qrCode));
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        List<Forklift> all = list();
        stats.setTotalForklifts(all.size());
        stats.setIdleCount((int) all.stream().filter(f -> "IDLE".equals(f.getWorkStatus())).count());
        stats.setWorkingCount((int) all.stream().filter(f -> "WORKING".equals(f.getWorkStatus())).count());
        stats.setMaintenanceCount((int) all.stream().filter(f -> "MAINTENANCE".equals(f.getWorkStatus())).count());
        stats.setLowBatteryCount((int) all.stream()
                .filter(f -> f.getBatteryLevel() != null && f.getBatteryLevel() < 20)
                .count());
        stats.setLowFuelCount((int) all.stream()
                .filter(f -> f.getFuelLevel() != null && f.getFuelLevel() < 20)
                .count());
        stats.setMaintenanceOverdueCount(getMaintenanceOverdue().size());
        return stats;
    }

    @Override
    public void updateLocation(Long id, String location, Double x, Double y) {
        Forklift forklift = getById(id);
        if (forklift == null) {
            throw new RuntimeException("叉车不存在");
        }
        forklift.setCurrentLocation(location);
        if (x != null) {
            forklift.setCurrentLocationX(BigDecimal.valueOf(x));
        }
        if (y != null) {
            forklift.setCurrentLocationY(BigDecimal.valueOf(y));
        }
        updateById(forklift);
    }

    @Override
    public void updateStatus(Long id, String workStatus) {
        Forklift forklift = getById(id);
        if (forklift == null) {
            throw new RuntimeException("叉车不存在");
        }
        forklift.setWorkStatus(workStatus);
        updateById(forklift);
    }

    @Override
    public void updateEnergy(Long id, Integer batteryLevel, Integer fuelLevel) {
        Forklift forklift = getById(id);
        if (forklift == null) {
            throw new RuntimeException("叉车不存在");
        }
        if (batteryLevel != null) {
            forklift.setBatteryLevel(batteryLevel);
        }
        if (fuelLevel != null) {
            forklift.setFuelLevel(fuelLevel);
        }
        updateById(forklift);
    }

    @Override
    public void updateMileage(Long id, Double addedKm, Double addedHours) {
        Forklift forklift = getById(id);
        if (forklift == null) {
            throw new RuntimeException("叉车不存在");
        }
        if (addedKm != null && addedKm > 0) {
            forklift.setTotalMileageKm(forklift.getTotalMileageKm().add(BigDecimal.valueOf(addedKm)));
        }
        if (addedHours != null && addedHours > 0) {
            forklift.setTotalRuntimeHours(forklift.getTotalRuntimeHours().add(BigDecimal.valueOf(addedHours)));
        }
        updateById(forklift);
    }

    @Override
    public List<Forklift> getMaintenanceOverdue() {
        return list(new LambdaQueryWrapper<Forklift>()
                .and(w -> w
                        .isNotNull(Forklift::getNextMaintenanceMileageKm)
                        .apply("total_mileage_km >= next_maintenance_mileage_km")
                )
                .or(w -> w
                        .isNotNull(Forklift::getNextMaintenanceHours)
                        .apply("total_runtime_hours >= next_maintenance_hours")
                )
        );
    }
}
