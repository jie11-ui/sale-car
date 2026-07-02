package com.carsales.service.impl;

import com.carsales.entity.Favorite;
import com.carsales.mapper.FavoriteMapper;
import com.carsales.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public boolean toggle(Integer userId, Integer vehicleId) {
        boolean already = favoriteMapper.countByUserAndVehicle(userId, vehicleId) > 0;
        if (already) {
            favoriteMapper.delete(userId, vehicleId);
            return false;
        } else {
            favoriteMapper.insert(userId, vehicleId);
            return true;
        }
    }

    @Override
    public boolean isFavorited(Integer userId, Integer vehicleId) {
        return favoriteMapper.countByUserAndVehicle(userId, vehicleId) > 0;
    }

    @Override
    public List<Favorite> getMyFavorites(Integer userId) {
        return favoriteMapper.findByUserId(userId);
    }
}
