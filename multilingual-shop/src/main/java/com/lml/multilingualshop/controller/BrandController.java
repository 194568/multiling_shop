package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.pojo.entiy.Brand;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.BrandService;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/brand")
public class BrandController {

    @Autowired
    private BrandService BrandService;


    @RequestMapping("/findBrandAll")
    public Result findBrandAll(){
        List<Brand> brandList = BrandService.findBrandAll();
        return Result.success(brandList);
    }

    @PostMapping("/addBrand")
    public Result addBrand(@RequestBody Brand brand){
        BrandService.addBrand(brand);
        return Result.success(null);
    }

    @PostMapping("/updateBrand")
    public Result updateBrand(@RequestBody Brand brand){
        BrandService.updateBrand(brand);
        return Result.success(null);
    }

    @DeleteMapping("/deleteBrand")
    public Result deleteBrand(@RequestParam Long id){
        BrandService.deleteBrand(id);
        return Result.success(null);
    }
}

