package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.Area;
import com.lml.multilingualshop.pojo.entiy.City;
import com.lml.multilingualshop.pojo.entiy.Province;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RegionMapper {
    @Select("SELECT * FROM t_province")
    List<Province> getAllProvinces();
    @Select("SELECT * FROM t_city WHERE provinceId = #{provinceId}")
    List<City> getCitiesByProvinceId(String provinceId);
    @Select("SELECT * FROM t_area WHERE cityId = #{cityId}")
    List<Area> getAreasByCityId(String cityId);
}
