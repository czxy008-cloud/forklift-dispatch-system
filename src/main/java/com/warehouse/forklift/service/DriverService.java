package com.warehouse.forklift.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.warehouse.forklift.entity.Driver;

import java.util.List;

public interface DriverService extends IService<Driver> {

    List<Driver> listByStatus(String status);

    List<Driver> getAvailableDrivers();
}
