package com.carsales.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类，对应数据库 user 表
 */
@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String avatarUrl;
    private String role;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
