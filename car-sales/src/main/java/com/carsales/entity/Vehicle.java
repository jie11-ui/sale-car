package com.carsales.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车型实体类，对应数据库 vehicle 表
 * @Data 是 Lombok 注解，自动生成 getter/setter/toString 等方法
 */
@Data
public class Vehicle {

    private Integer id;

    /** 所属品牌ID */
    private Integer brandId;

    /** 车型名称，如 "7系 760Li xDrive" */
    private String name;

    /**
     * 车型分类
     * sedan  = 豪华轿车
     * suv    = 豪华SUV
     * sports = 超级跑车
     * ev     = 纯电动
     * hybrid = 混合动力
     */
    private String category;

    /** 起售价（万元） */
    private BigDecimal priceFrom;

    /** 最高售价（万元） */
    private BigDecimal priceTo;

    /** 最大功率（HP） */
    private Integer power;

    /** 0-100 加速时间（秒） */
    private BigDecimal acceleration;

    /** 最高车速（km/h） */
    private Integer topSpeed;

    /** 能源类型：gasoline / electric / hybrid */
    private String fuelType;

    /** 发动机描述，如 "V8 双涡轮增压" */
    private String engine;

    /** 车型主图地址 */
    private String imageUrl;

    /** 车型详细描述 */
    private String description;

    /** 徽章类型：new / sale / ev / limited / none */
    private String badge;

    /** 徽章文字，如 "全新上市" */
    private String badgeText;

    /** 状态：1上架 0下架 */
    private Integer status;

    /** 排序 */
    private Integer sort;

    private Date createTime;
    private Date updateTime;

    // ---- 关联字段（查询时带出品牌信息，不存数据库）----
    /** 品牌中文名，从 brand 表关联查询 */
    private String brandNameZh;

    /** 品牌英文名 */
    private String brandName;
}
