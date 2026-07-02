package com.carsales.entity;

import lombok.Data;
import java.util.Date;

/**
 * 试驾预约实体类，对应数据库 test_drive 表
 */
@Data
public class TestDrive {

    private Integer id;

    /** 用户ID，未登录时为 null */
    private Integer userId;

    /** 预约的车型ID */
    private Integer vehicleId;

    /** 预约人姓名 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 预约日期 */
    private Date appointDate;

    /** 预约时段，如 "10:00-11:00" */
    private String appointTime;

    /** 备注 */
    private String note;

    /**
     * 预约状态
     * 0 = 待确认
     * 1 = 已确认
     * 2 = 已完成
     * 3 = 已取消
     */
    private Integer status;

    private Date createTime;

    // ---- 关联字段 ----
    /** 预约的车型名称 */
    private String vehicleName;

    /** 品牌名称 */
    private String brandName;
}
