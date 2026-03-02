package com.lml.multilingualshop.service.common;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.pojo.entiy.RolePermission;

import java.util.List;

public interface RolePermissionService {
    void addInBatchRolePermission(List<RolePermission> rolePermissions);

    void updateRolePermissionByRid(List<RolePermission> rolePermissions);

    void deleteRolePermissionByRid(Long rid);

    void deleteRolePermissionByPid(Long pid);
}
