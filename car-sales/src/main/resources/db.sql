-- ==========================================
-- 汽车销售平台 数据库初始化脚本
-- 在 MySQL 中执行这个文件即可建好所有表
-- ==========================================

CREATE DATABASE IF NOT EXISTS car_sales DEFAULT CHARACTER SET utf8mb4;
USE car_sales;

-- ---- 品牌表 ----
CREATE TABLE IF NOT EXISTS brand (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '品牌ID',
    name        VARCHAR(50)  NOT NULL COMMENT '品牌英文名，如 BMW',
    name_zh     VARCHAR(50)  NOT NULL COMMENT '品牌中文名，如 宝马',
    logo_url    VARCHAR(255) COMMENT '品牌Logo图片地址',
    country     VARCHAR(50)  COMMENT '品牌所属国家',
    description TEXT         COMMENT '品牌介绍',
    sort        INT DEFAULT 0 COMMENT '排序（数字越小越靠前）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汽车品牌表';

-- ---- 车型表 ----
CREATE TABLE IF NOT EXISTS vehicle (
    id           INT PRIMARY KEY AUTO_INCREMENT COMMENT '车型ID',
    brand_id     INT         NOT NULL COMMENT '所属品牌ID，关联 brand 表',
    name         VARCHAR(100) NOT NULL COMMENT '车型名称，如 7系 760Li',
    category     VARCHAR(20)  NOT NULL COMMENT '车型分类：sedan/suv/sports/ev/hybrid',
    price_from   DECIMAL(10,2) NOT NULL COMMENT '起售价（万元）',
    price_to     DECIMAL(10,2) COMMENT '最高售价（万元），选配车型用',
    power        INT          COMMENT '最大功率（HP）',
    acceleration DECIMAL(4,1) COMMENT '0-100加速时间（秒）',
    top_speed    INT          COMMENT '最高车速（km/h）',
    fuel_type    VARCHAR(20)  COMMENT '能源类型：gasoline/electric/hybrid',
    engine       VARCHAR(50)  COMMENT '发动机描述，如 V8 双涡轮增压',
    image_url    VARCHAR(255) COMMENT '车型主图地址',
    description  TEXT         COMMENT '车型详细描述',
    badge        VARCHAR(20)  DEFAULT 'none' COMMENT '徽章类型：new/sale/ev/limited/none',
    badge_text   VARCHAR(20)  COMMENT '徽章文字，如 全新上市',
    status       TINYINT      DEFAULT 1 COMMENT '状态：1上架 0下架',
    sort         INT          DEFAULT 0 COMMENT '排序',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (brand_id) REFERENCES brand(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车型表';

-- ---- 用户表 ----
CREATE TABLE IF NOT EXISTS user (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255) NOT NULL COMMENT '密码（加密存储，不能明文）',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    avatar_url  VARCHAR(255) COMMENT '头像地址',
    role        VARCHAR(20)  DEFAULT 'user' COMMENT '角色：user普通用户 admin管理员',
    status      TINYINT      DEFAULT 1 COMMENT '状态：1正常 0禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---- 试驾预约表 ----
CREATE TABLE IF NOT EXISTS test_drive (
    id           INT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    user_id      INT         COMMENT '用户ID（未登录用户为空）',
    vehicle_id   INT         NOT NULL COMMENT '预约车型ID',
    name         VARCHAR(50) NOT NULL COMMENT '预约人姓名',
    phone        VARCHAR(20) NOT NULL COMMENT '联系电话',
    appoint_date DATE        NOT NULL COMMENT '预约日期',
    appoint_time VARCHAR(20) NOT NULL COMMENT '预约时段，如 10:00-11:00',
    note         VARCHAR(500) COMMENT '备注',
    status       TINYINT     DEFAULT 0 COMMENT '状态：0待确认 1已确认 2已完成 3已取消',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试驾预约表';

-- ---- 收藏表 ----
CREATE TABLE IF NOT EXISTS favorite (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL COMMENT '用户ID',
    vehicle_id  INT NOT NULL COMMENT '车型ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_vehicle (user_id, vehicle_id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- ---- 资讯表 ----
CREATE TABLE IF NOT EXISTS news (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    title        VARCHAR(200) NOT NULL COMMENT '标题',
    category     VARCHAR(50)  COMMENT '分类，如 行业动态',
    cover_url    VARCHAR(255) COMMENT '封面图地址',
    content      TEXT         COMMENT '正文内容',
    view_count   INT DEFAULT 0 COMMENT '浏览次数',
    status       TINYINT DEFAULT 1 COMMENT '1发布 0草稿',
    create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯文章表';

-- ==========================================
-- 初始测试数据
-- ==========================================

INSERT INTO brand (name, name_zh, country, sort) VALUES
('BMW', '宝马', '德国', 1),
('MERCEDES-BENZ', '奔驰', '德国', 2),
('AUDI', '奥迪', '德国', 3),
('PORSCHE', '保时捷', '德国', 4),
('FERRARI', '法拉利', '意大利', 5),
('ROLLS-ROYCE', '劳斯莱斯', '英国', 6);

INSERT INTO vehicle (brand_id, name, category, price_from, power, acceleration, fuel_type, engine, badge, badge_text, description) VALUES
(1, '7系 760Li xDrive', 'sedan', 162.00, 544, 4.1, 'gasoline', 'V8 双涡轮增压', 'new', '全新上市', 'BMW旗舰豪华轿车，搭载V8发动机'),
(2, 'S-Class AMG Line', 'sedan', 108.00, 503, 4.3, 'gasoline', '直列六缸涡轮增压', 'none', null, '奔驰旗舰S级，重新定义豪华轿车标杆'),
(3, 'e-tron GT RS', 'ev', 148.00, 598, 3.3, 'electric', '双电机四驱', 'ev', '纯电动', '奥迪纯电旗舰，续航598km'),
(4, 'Cayenne Turbo GT', 'suv', 228.00, 640, 3.3, 'gasoline', 'V8 双涡轮增压', 'sale', '限时优惠', '保时捷最强SUV'),
(5, 'Roma Spider', 'sports', 380.00, 620, 3.4, 'gasoline', 'V8 发动机', 'limited', '限量发售', '法拉利敞篷跑车'),
(6, 'Phantom VIII', 'sedan', 780.00, 571, 5.1, 'gasoline', 'V12 发动机', 'limited', '尊享定制', '劳斯莱斯顶级旗舰');

INSERT INTO news (title, category, content) VALUES
('2025上海车展：多款豪华品牌全球首发', '行业动态', '2025年上海国际车展盛大开幕...'),
('2025 Q1豪华车市场报告：纯电动销量同比增长68%', '市场报告', '据最新数据显示...'),
('如何选择适合自己的豪华轿车？专家深度评测', '用车指南', '购买豪华轿车前需要考虑...');
