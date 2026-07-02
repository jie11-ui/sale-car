package com.carsales.service.impl;

import com.carsales.entity.Vehicle;
import com.carsales.mapper.VehicleMapper;
import com.carsales.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 车型业务逻辑实现类
 *
 * Redis 缓存策略：
 *   查询时 → 先查 Redis，有就直接返回；没有就查数据库，查完存入 Redis
 *   这种策略叫"旁路缓存（Cache Aside）"，是最常用的缓存方案
 */
@Slf4j
@Service
public class VehicleServiceImpl implements VehicleService {

    // Redis 中的 key 前缀，避免和其他缓存冲突
    private static final String CACHE_VEHICLE_LIST     = "vehicle:list:";
    private static final String CACHE_VEHICLE_DETAIL   = "vehicle:detail:";
    private static final String CACHE_VEHICLE_FEATURED = "vehicle:featured";

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 从配置文件读取缓存时间，方便修改
    @Value("${car-sales.cache.vehicle-list-ttl:300}")
    private long listCacheTtl;

    @Value("${car-sales.cache.vehicle-detail-ttl:600}")
    private long detailCacheTtl;

    @Override
    public List<Vehicle> getVehicleList(String category, Integer brandId) {
        // 用分类和品牌ID拼 Redis Key，不同筛选条件对应不同缓存
        String cacheKey = CACHE_VEHICLE_LIST + category + ":" + brandId;

        // 第一步：先查 Redis
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.info("命中缓存：{}", cacheKey);
            return (List<Vehicle>) cached;
        }

        // 第二步：Redis 没有，查数据库
        log.info("未命中缓存，查询数据库：category={}, brandId={}", category, brandId);
        List<Vehicle> list = vehicleMapper.selectList(category, brandId);

        // 第三步：把结果存入 Redis，设置过期时间
        redisTemplate.opsForValue().set(cacheKey, list, listCacheTtl, TimeUnit.SECONDS);

        return list;
    }

    @Override
    public List<Vehicle> getFeaturedVehicles() {
        // 首页推荐，固定 key
        Object cached = redisTemplate.opsForValue().get(CACHE_VEHICLE_FEATURED);
        if (cached != null) {
            return (List<Vehicle>) cached;
        }
        List<Vehicle> list = vehicleMapper.selectFeatured();
        redisTemplate.opsForValue().set(CACHE_VEHICLE_FEATURED, list, listCacheTtl, TimeUnit.SECONDS);
        return list;
    }

    @Override
    public Vehicle getVehicleById(Integer id) {
        String cacheKey = CACHE_VEHICLE_DETAIL + id;

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (Vehicle) cached;
        }

        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle != null) {
            redisTemplate.opsForValue().set(cacheKey, vehicle, detailCacheTtl, TimeUnit.SECONDS);
        }
        return vehicle;
    }
}
