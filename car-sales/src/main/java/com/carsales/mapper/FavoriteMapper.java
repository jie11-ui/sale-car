package com.carsales.mapper;

import com.carsales.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    // 检查是否已收藏
    int countByUserAndVehicle(@Param("userId") Integer userId, @Param("vehicleId") Integer vehicleId);
    // 添加收藏
    int insert(@Param("userId") Integer userId, @Param("vehicleId") Integer vehicleId);
    // 取消收藏
    int delete(@Param("userId") Integer userId, @Param("vehicleId") Integer vehicleId);
    // 查询我的收藏列表（带车型信息）
    List<Favorite> findByUserId(@Param("userId") Integer userId);
}
