package com.carsales.service.impl;

import com.carsales.entity.TestDrive;
import com.carsales.mapper.TestDriveMapper;
import com.carsales.service.TestDriveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TestDriveServiceImpl implements TestDriveService {

    @Autowired
    private TestDriveMapper testDriveMapper;

    @Override
    public void submitBooking(TestDrive testDrive) {
        // 这里可以加业务校验，比如：同一手机号同一天只能预约一次
        testDriveMapper.insert(testDrive);
        log.info("试驾预约提交成功：{} 预约了车型ID {}", testDrive.getName(), testDrive.getVehicleId());
    }
}
