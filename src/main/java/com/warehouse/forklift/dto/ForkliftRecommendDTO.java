package com.warehouse.forklift.dto;

import java.math.BigDecimal;

public class ForkliftRecommendDTO {
    private Long forkliftId;
    private String vehicleCode;
    private String model;
    private Integer loadCapacityKg;
    private String currentLocation;
    private BigDecimal distance;
    private int score;
    private String reason;

    public Long getForkliftId() { return forkliftId; }
    public void setForkliftId(Long forkliftId) { this.forkliftId = forkliftId; }
    public String getVehicleCode() { return vehicleCode; }
    public void setVehicleCode(String vehicleCode) { this.vehicleCode = vehicleCode; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getLoadCapacityKg() { return loadCapacityKg; }
    public void setLoadCapacityKg(Integer loadCapacityKg) { this.loadCapacityKg = loadCapacityKg; }
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    public BigDecimal getDistance() { return distance; }
    public void setDistance(BigDecimal distance) { this.distance = distance; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
