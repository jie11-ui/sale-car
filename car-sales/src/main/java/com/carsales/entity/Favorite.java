package com.carsales.entity;

import lombok.Data;
import java.util.Date;

/**
 * 收藏实体类，对应数据库 favorite 表
 */
@Data
public class Favorite {
    private Integer id;
    private Integer userId;
    private Integer vehicleId;
    private Date createTime;

    // 关联车型信息（查询时带出）
    private String vehicleName;
    private String brandNameZh;
    private String imageUrl;
    private java.math.BigDecimal priceFrom;
    private String badge;
    private String badgeText;
}
