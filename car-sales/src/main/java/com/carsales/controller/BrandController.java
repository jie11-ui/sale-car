package com.carsales.controller;

import com.carsales.entity.Brand;
import com.carsales.mapper.BrandMapper;
import com.carsales.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品牌接口
 * GET /api/brands     查询所有品牌
 */
@RestController
@RequestMapping("/api/brands")
@CrossOrigin(origins = "*")
public class BrandController {

    @Autowired
    private BrandMapper brandMapper;

    @GetMapping
    public Result<List<Brand>> getAllBrands() {
        return Result.success(brandMapper.selectAll());
    }
}
