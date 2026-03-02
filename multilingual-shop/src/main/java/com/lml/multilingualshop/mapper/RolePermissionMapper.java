package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.pojo.entiy.RolePermission;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RolePermissionMapper {
    void insertBatchRolePermissionByRid(List<RolePermission> rolePermissions);

    void deleteRolePermissionByRid(Long rid);

    void deleteRolePermissionByPid(Long pid);
}
