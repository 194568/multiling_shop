package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.mapper.RegionMapper;
import com.lml.multilingualshop.pojo.entiy.Area;
import com.lml.multilingualshop.pojo.entiy.City;
import com.lml.multilingualshop.pojo.entiy.Province;
import com.lml.multilingualshop.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegionServiceImpl implements RegionService {

    @Autowired
    private RegionMapper regionMapper;

    @Override
    public List<Province> getAllProvinces() {
        return regionMapper.getAllProvinces();
    }

    @Override
    public List<City> getCitiesByProvinceId(String provinceId) {
        return regionMapper.getCitiesByProvinceId(provinceId);
    }

    @Override
    public List<Area> getAreasByCityId(String cityId) {
        return regionMapper.getAreasByCityId(cityId);
    }
}
