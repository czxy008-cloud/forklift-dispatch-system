package com.warehouse.forklift.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("forklift")
public class Forklift {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String vehicleCode;
    private String model;
    private String manufacturer;
    private Integer loadCapacityKg;
    private String fuelType;
    private LocalDate purchaseDate;
    private String currentLocation;
    private BigDecimal currentLocationX;
    private BigDecimal currentLocationY;
    private String workStatus;
    private Integer batteryLevel;
    private Integer fuelLevel;
    private BigDecimal totalMileageKm;
    private BigDecimal totalRuntimeHours;
    private BigDecimal nextMaintenanceMileageKm;
    private BigDecimal nextMaintenanceHours;
    private BigDecimal maintenanceIntervalKm;
    private BigDecimal maintenanceIntervalHours;
    private LocalDate lastMaintenanceDate;
    private String qrCode;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVehicleCode() { return vehicleCode; }
    public void setVehicleCode(String vehicleCode) { this.vehicleCode = vehicleCode; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public Integer getLoadCapacityKg() { return loadCapacityKg; }
    public void setLoadCapacityKg(Integer loadCapacityKg) { this.loadCapacityKg = loadCapacityKg; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    public BigDecimal getCurrentLocationX() { return currentLocationX; }
    public void setCurrentLocationX(BigDecimal currentLocationX) { this.currentLocationX = currentLocationX; }
    public BigDecimal getCurrentLocationY() { return currentLocationY; }
    public void setCurrentLocationY(BigDecimal currentLocationY) { this.currentLocationY = currentLocationY; }
    public String getWorkStatus() { return workStatus; }
    public void setWorkStatus(String workStatus) { this.workStatus = workStatus; }
    public Integer getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(Integer batteryLevel) { this.batteryLevel = batteryLevel; }
    public Integer getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(Integer fuelLevel) { this.fuelLevel = fuelLevel; }
    public BigDecimal getTotalMileageKm() { return totalMileageKm; }
    public void setTotalMileageKm(BigDecimal totalMileageKm) { this.totalMileageKm = totalMileageKm; }
    public BigDecimal getTotalRuntimeHours() { return totalRuntimeHours; }
    public void setTotalRuntimeHours(BigDecimal totalRuntimeHours) { this.totalRuntimeHours = totalRuntimeHours; }
    public BigDecimal getNextMaintenanceMileageKm() { return nextMaintenanceMileageKm; }
    public void setNextMaintenanceMileageKm(BigDecimal nextMaintenanceMileageKm) { this.nextMaintenanceMileageKm = nextMaintenanceMileageKm; }
    public BigDecimal getNextMaintenanceHours() { return nextMaintenanceHours; }
    public void setNextMaintenanceHours(BigDecimal nextMaintenanceHours) { this.nextMaintenanceHours = nextMaintenanceHours; }
    public BigDecimal getMaintenanceIntervalKm() { return maintenanceIntervalKm; }
    public void setMaintenanceIntervalKm(BigDecimal maintenanceIntervalKm) { this.maintenanceIntervalKm = maintenanceIntervalKm; }
    public BigDecimal getMaintenanceIntervalHours() { return maintenanceIntervalHours; }
    public void setMaintenanceIntervalHours(BigDecimal maintenanceIntervalHours) { this.maintenanceIntervalHours = maintenanceIntervalHours; }
    public LocalDate getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) { this.lastMaintenanceDate = lastMaintenanceDate; }
    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
