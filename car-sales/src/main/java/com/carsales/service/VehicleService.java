package com.carsales.service;

import com.carsales.entity.Vehicle;
import java.util.List;

/**
 * 车型业务逻辑接口
 * Controller 只调用这里的方法，不直接碰 Mapper
 */
public interface VehicleService {

    /**
     * 获取车型列表
     * 先查 Redis 缓存，缓存没有再查数据库
     * @param category 分类筛选，null 则查全部
     * @param brandId  品牌筛选，null 则不过滤
     */
    List<Vehicle> getVehicleList(String category, Integer brandId);

    /**
     * 获取首页推荐车型
     * 这个接口访问频率最高，缓存时间设长一点
     */
    List<Vehicle> getFeaturedVehicles();

    /**
     * 获取车型详情
     * @param id 车型ID
     */
    Vehicle getVehicleById(Integer id);
}
