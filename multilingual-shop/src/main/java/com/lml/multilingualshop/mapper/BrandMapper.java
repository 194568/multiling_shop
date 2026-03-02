package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.Brand;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BrandMapper {
    @Select("select * from t_brand")
    List<Brand> selectAll();
    @Insert("insert into t_brand(name,nameEn) values(#{name},#{nameEn})")
    void addBrand(Brand brand);
    @Update("update t_brand set name=#{name},nameEn=#{nameEn} where id=#{id}")
    void updateBrand(Brand brand);
    @Delete("delete from t_brand where id= #{id}")
    void deleteBrand(Long id);
}
