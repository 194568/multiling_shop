package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.Address;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressMapper {
    @Select("SELECT * FROM t_address WHERE userId = #{userId}")
    List<Address> getAddressListByUserId(Long userId);

    @Insert("INSERT INTO t_address (userId, provinceName, cityName, areaName, mobile, address, contact,zipCode,provinceNameEn,cityNameEn,areaNameEn,addressEn,contactEn) " +
            "VALUES (#{userId}, #{provinceName}, #{cityName}, #{areaName}, #{mobile}, #{address}, #{contact}, #{zipCode},#{provinceNameEn}, #{cityNameEn}, #{areaNameEn},#{addressEn}, #{contactEn})")
    void addAddress(Address address);
}
