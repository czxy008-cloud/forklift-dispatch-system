package com.warehouse.forklift.dto;

public class DashboardStatsDTO {
    private int totalForklifts;
    private int idleCount;
    private int workingCount;
    private int maintenanceCount;
    private int pendingTasks;
    private int pendingMaintenanceOrders;
    private int lowBatteryCount;
    private int lowFuelCount;
    private int maintenanceOverdueCount;

    public int getTotalForklifts() { return totalForklifts; }
    public void setTotalForklifts(int totalForklifts) { this.totalForklifts = totalForklifts; }
    public int getIdleCount() { return idleCount; }
    public void setIdleCount(int idleCount) { this.idleCount = idleCount; }
    public int getWorkingCount() { return workingCount; }
    public void setWorkingCount(int workingCount) { this.workingCount = workingCount; }
    public int getMaintenanceCount() { return maintenanceCount; }
    public void setMaintenanceCount(int maintenanceCount) { this.maintenanceCount = maintenanceCount; }
    public int getPendingTasks() { return pendingTasks; }
    public void setPendingTasks(int pendingTasks) { this.pendingTasks = pendingTasks; }
    public int getPendingMaintenanceOrders() { return pendingMaintenanceOrders; }
    public void setPendingMaintenanceOrders(int pendingMaintenanceOrders) { this.pendingMaintenanceOrders = pendingMaintenanceOrders; }
    public int getLowBatteryCount() { return lowBatteryCount; }
    public void setLowBatteryCount(int lowBatteryCount) { this.lowBatteryCount = lowBatteryCount; }
    public int getLowFuelCount() { return lowFuelCount; }
    public void setLowFuelCount(int lowFuelCount) { this.lowFuelCount = lowFuelCount; }
    public int getMaintenanceOverdueCount() { return maintenanceOverdueCount; }
    public void setMaintenanceOverdueCount(int maintenanceOverdueCount) { this.maintenanceOverdueCount = maintenanceOverdueCount; }
}
