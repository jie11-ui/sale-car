package com.carsales.mapper;

import com.carsales.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 车型数据库操作接口
 * 方法名和 VehicleMapper.xml 里的 id 对应
 */
@Mapper
public interface VehicleMapper {

    /**
     * 查询车型列表（支持按分类筛选）
     * @param category 车型分类，传 null 则查全部
     * @param brandId  品牌ID，传 null 则不过滤品牌
     */
    List<Vehicle> selectList(@Param("category") String category,
                             @Param("brandId") Integer brandId);

    /**
     * 根据ID查询车型详情
     */
    Vehicle selectById(@Param("id") Integer id);

    /**
     * 查询首页推荐车型（取前6条上架车型）
     */
    List<Vehicle> selectFeatured();
}
