package com.carsales.mapper;

import com.carsales.entity.Brand;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 品牌数据库操作接口
 */
@Mapper
public interface BrandMapper {

    /** 查询所有品牌（带车型数量） */
    List<Brand> selectAll();
}
