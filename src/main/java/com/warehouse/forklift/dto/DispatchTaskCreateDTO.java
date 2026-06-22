package com.warehouse.forklift.dto;

import java.math.BigDecimal;

public class DispatchTaskCreateDTO {
    private String fromLocation;
    private String toLocation;
    private String cargoDescription;
    private Integer cargoWeightKg;
    private String priority;
    private String remark;
    private String createBy;
    private BigDecimal fromX;
    private BigDecimal fromY;
    private BigDecimal toX;
    private BigDecimal toY;

    public String getFromLocation() { return fromLocation; }
    public void setFromLocation(String fromLocation) { this.fromLocation = fromLocation; }
    public String getToLocation() { return toLocation; }
    public void setToLocation(String toLocation) { this.toLocation = toLocation; }
    public String getCargoDescription() { return cargoDescription; }
    public void setCargoDescription(String cargoDescription) { this.cargoDescription = cargoDescription; }
    public Integer getCargoWeightKg() { return cargoWeightKg; }
    public void setCargoWeightKg(Integer cargoWeightKg) { this.cargoWeightKg = cargoWeightKg; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public BigDecimal getFromX() { return fromX; }
    public void setFromX(BigDecimal fromX) { this.fromX = fromX; }
    public BigDecimal getFromY() { return fromY; }
    public void setFromY(BigDecimal fromY) { this.fromY = fromY; }
    public BigDecimal getToX() { return toX; }
    public void setToX(BigDecimal toX) { this.toX = toX; }
    public BigDecimal getToY() { return toY; }
    public void setToY(BigDecimal toY) { this.toY = toY; }
}
