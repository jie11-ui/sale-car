package com.carsales.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Brand {
    private Integer id;
    private String name;
    private String nameZh;
    private String logoUrl;
    private String country;
    private String description;
    private Integer founded;
    private Double priceFrom;
    private String region;
    private Integer sort;
    private Date createTime;
    private Date updateTime;

    // 查询时计算，不存数据库
    private Integer vehicleCount;
}
