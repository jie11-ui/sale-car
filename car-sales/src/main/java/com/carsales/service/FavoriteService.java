package com.carsales.service;

import com.carsales.entity.Favorite;
import java.util.List;

public interface FavoriteService {
    /** 收藏/取消收藏（切换），返回 true=已收藏 false=已取消 */
    boolean toggle(Integer userId, Integer vehicleId);
    /** 检查是否收藏 */
    boolean isFavorited(Integer userId, Integer vehicleId);
    /** 获取用户收藏列表 */
    List<Favorite> getMyFavorites(Integer userId);
}
