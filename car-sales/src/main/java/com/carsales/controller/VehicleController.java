package com.carsales.controller;

import com.carsales.entity.Vehicle;
import com.carsales.service.VehicleService;
import com.carsales.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车型接口
 *
 * 前端通过 fetch 或 axios 调用这些接口获取数据
 *
 * 接口列表：
 *   GET  /api/vehicles              查询车型列表
 *   GET  /api/vehicles/featured     查询首页推荐车型
 *   GET  /api/vehicles/{id}         查询车型详情
 */
@Slf4j
@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")  // 允许跨域，开发阶段方便前端调试
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    /**
     * 查询车型列表
     * 前端调用示例：fetch('/api/vehicles?category=suv')
     */
    @GetMapping
    public Result<List<Vehicle>> getVehicleList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer brandId) {
        List<Vehicle> list = vehicleService.getVehicleList(category, brandId);
        return Result.success(list);
    }

    /**
     * 首页推荐车型
     * 前端调用示例：fetch('/api/vehicles/featured')
     */
    @GetMapping("/featured")
    public Result<List<Vehicle>> getFeatured() {
        return Result.success(vehicleService.getFeaturedVehicles());
    }

    /**
     * 车型详情
     * 前端调用示例：fetch('/api/vehicles/1')
     */
    @GetMapping("/{id}")
    public Result<Vehicle> getDetail(@PathVariable Integer id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            return Result.error(404, "车型不存在");
        }
        return Result.success(vehicle);
    }
}
