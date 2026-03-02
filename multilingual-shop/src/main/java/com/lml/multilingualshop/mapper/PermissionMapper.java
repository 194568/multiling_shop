package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.PermissionDTO;
import com.lml.multilingualshop.pojo.entiy.Permission;
import com.lml.multilingualshop.pojo.res.Result;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PermissionMapper {
    @Select("select * from t_permission")
    List<Permission> selectAll();
    @Insert("insert into t_permission(permissionName,url,permissionExp) values(#{permissionName},#{url},#{permissionExp})")
    void addPermission(PermissionDTO  permissionDTO);
    @Delete("delete from t_permission where pid=#{pid}")
    void deletePermissionByPid(Long pid);
    @Update("update t_permission set permissionName=#{permissionName},url=#{url},permissionExp=#{permissionExp} where pid=#{pid}")
    void updatePermission(PermissionDTO permissionDTO);
}
