package com.carsales;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 汽车销售平台 启动类
 * 直接运行 main 方法即可启动项目
 */
@SpringBootApplication
@MapperScan("com.carsales.mapper")  // 扫描 mapper 接口，不用每个都写 @Mapper
public class CarSalesApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarSalesApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  汽车销售平台启动成功！");
        System.out.println("  访问地址：http://localhost:8080");
        System.out.println("==========================================");
        System.out.println("  欢迎使用！");
    }
}
