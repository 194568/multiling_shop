package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.AdminDTO;
import com.lml.multilingualshop.pojo.entiy.Admin;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AdminMapper {
    @Select("select * from t_admin where username=#{username}")
    Admin selectByUsername(String username);

    Admin findById(Long aid);

    List<Admin> findAdminRPAll();

    @Select("select * from t_admin")
    List<Admin> selectAll();

    void addAdminWithRole(AdminDTO adminDTO);

    @Update("update t_admin set username=#{username},password=#{password} where aid=#{aid}")
    void updateAdmin(Admin admin);
    @Delete("delete from t_admin where aid=#{aid}")
    void deleteAdminByAid(Long aid);
}
