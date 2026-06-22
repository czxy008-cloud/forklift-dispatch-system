package com.warehouse.forklift.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.forklift.entity.Driver;
import com.warehouse.forklift.mapper.DriverMapper;
import com.warehouse.forklift.service.DriverService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverServiceImpl extends ServiceImpl<DriverMapper, Driver> implements DriverService {

    @Override
    public List<Driver> listByStatus(String status) {
        return list(new LambdaQueryWrapper<Driver>().eq(Driver::getStatus, status));
    }

    @Override
    public List<Driver> getAvailableDrivers() {
        return list(new LambdaQueryWrapper<Driver>()
                .eq(Driver::getStatus, "ON_DUTY")
                .isNull(Driver::getCurrentForkliftId));
    }
}
