package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.PermissionDTO;
import com.lml.multilingualshop.pojo.entiy.Permission;
import com.lml.multilingualshop.pojo.res.Result;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public interface PermissionService {
    Result findPerAll();

    void addPermission(PermissionDTO permissionDTO);

    void deletePermission(Long pid);

    void updatePermission(PermissionDTO permissionDTO);
}
