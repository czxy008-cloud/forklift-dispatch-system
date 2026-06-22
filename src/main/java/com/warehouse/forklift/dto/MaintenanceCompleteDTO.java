package com.warehouse.forklift.dto;

import java.math.BigDecimal;

public class MaintenanceCompleteDTO {
    private Long orderId;
    private String afterPhotos;
    private String replacedParts;
    private BigDecimal cost;
    private String maintenancePerson;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getAfterPhotos() { return afterPhotos; }
    public void setAfterPhotos(String afterPhotos) { this.afterPhotos = afterPhotos; }
    public String getReplacedParts() { return replacedParts; }
    public void setReplacedParts(String replacedParts) { this.replacedParts = replacedParts; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public String getMaintenancePerson() { return maintenancePerson; }
    public void setMaintenancePerson(String maintenancePerson) { this.maintenancePerson = maintenancePerson; }
}
