package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.AdminRole;
import com.lml.multilingualshop.pojo.entiy.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoleMapper {

    List<Role> selectRPAll();

    @Select("select * from t_role")
    List<Role> selectRoles();
    @Select("select * from t_role where roleName=#{roleName}")
    Role selectByRoleName(String roleName);

    @Update("update t_role set roleName=#{roleName},roleDesc=#{roleDesc} where rid=#{rid}")
    void updateRoleByRid(Role role);

    @Delete("delete from t_role where rid=#{rid}")
    void deleteRoleByRid(Long rid);

    void insertRole(Role role);
}
