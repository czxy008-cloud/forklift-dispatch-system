package com.warehouse.forklift.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("maintenance_order")
public class MaintenanceOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderCode;
    private Long forkliftId;
    private String maintenanceType;
    private String triggerReason;
    private BigDecimal triggerMileageKm;
    private BigDecimal triggerRuntimeHours;
    private String description;
    private String status;
    private String beforePhotos;
    private String afterPhotos;
    private String replacedParts;
    private LocalDate maintenanceDate;
    private String maintenancePerson;
    private BigDecimal cost;
    private BigDecimal nextMaintenanceMileageKm;
    private BigDecimal nextMaintenanceHours;
    private LocalDateTime completeTime;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public Long getForkliftId() { return forkliftId; }
    public void setForkliftId(Long forkliftId) { this.forkliftId = forkliftId; }
    public String getMaintenanceType() { return maintenanceType; }
    public void setMaintenanceType(String maintenanceType) { this.maintenanceType = maintenanceType; }
    public String getTriggerReason() { return triggerReason; }
    public void setTriggerReason(String triggerReason) { this.triggerReason = triggerReason; }
    public BigDecimal getTriggerMileageKm() { return triggerMileageKm; }
    public void setTriggerMileageKm(BigDecimal triggerMileageKm) { this.triggerMileageKm = triggerMileageKm; }
    public BigDecimal getTriggerRuntimeHours() { return triggerRuntimeHours; }
    public void setTriggerRuntimeHours(BigDecimal triggerRuntimeHours) { this.triggerRuntimeHours = triggerRuntimeHours; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBeforePhotos() { return beforePhotos; }
    public void setBeforePhotos(String beforePhotos) { this.beforePhotos = beforePhotos; }
    public String getAfterPhotos() { return afterPhotos; }
    public void setAfterPhotos(String afterPhotos) { this.afterPhotos = afterPhotos; }
    public String getReplacedParts() { return replacedParts; }
    public void setReplacedParts(String replacedParts) { this.replacedParts = replacedParts; }
    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDate maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public String getMaintenancePerson() { return maintenancePerson; }
    public void setMaintenancePerson(String maintenancePerson) { this.maintenancePerson = maintenancePerson; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public BigDecimal getNextMaintenanceMileageKm() { return nextMaintenanceMileageKm; }
    public void setNextMaintenanceMileageKm(BigDecimal nextMaintenanceMileageKm) { this.nextMaintenanceMileageKm = nextMaintenanceMileageKm; }
    public BigDecimal getNextMaintenanceHours() { return nextMaintenanceHours; }
    public void setNextMaintenanceHours(BigDecimal nextMaintenanceHours) { this.nextMaintenanceHours = nextMaintenanceHours; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
