package com.carsales.controller;

import com.carsales.entity.TestDrive;
import com.carsales.service.TestDriveService;
import com.carsales.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 试驾预约接口
 *
 * POST /api/test-drive          提交预约
 */
@RestController
@RequestMapping("/api/test-drive")
@CrossOrigin(origins = "*")
public class TestDriveController {

    @Autowired
    private TestDriveService testDriveService;

    /**
     * 提交试驾预约
     * 前端调用示例：
     *   fetch('/api/test-drive', {
     *     method: 'POST',
     *     headers: { 'Content-Type': 'application/json' },
     *     body: JSON.stringify({ vehicleId: 1, name: '张三', phone: '138xxxx' })
     *   })
     */
    @PostMapping
    public Result<Void> submitBooking(@RequestBody TestDrive testDrive) {
        testDriveService.submitBooking(testDrive);
        return Result.success();
    }
}
