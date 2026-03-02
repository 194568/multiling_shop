package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.pojo.entiy.Area;
import com.lml.multilingualshop.pojo.entiy.City;
import com.lml.multilingualshop.pojo.entiy.Province;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/region")
public class RegionController {
    @Autowired
    private RegionService regionService;

    @GetMapping("/provinces")
    public Result getProvinces() {
        List<Province> list = regionService.getAllProvinces();
        return Result.success(list);
    }

    @GetMapping("/cities")
    public Result getCities(@RequestParam("provinceId") String provinceId) {
        List<City> list = regionService.getCitiesByProvinceId(provinceId);
        return Result.success(list);
    }


    @GetMapping("/areas")
    public Result getAreas(@RequestParam("cityId") String cityId) {
        List<Area> list = regionService.getAreasByCityId(cityId);
        return Result.success(list);
    }
}
