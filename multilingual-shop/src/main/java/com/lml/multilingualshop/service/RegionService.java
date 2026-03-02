package com.lml.multilingualshop.service;

import com.lml.multilingualshop.pojo.entiy.Area;
import com.lml.multilingualshop.pojo.entiy.City;
import com.lml.multilingualshop.pojo.entiy.Province;

import java.util.List;

public interface RegionService {
    List<Province> getAllProvinces();
    List<City> getCitiesByProvinceId(String provinceId);
    List<Area> getAreasByCityId(String cityId);
}
