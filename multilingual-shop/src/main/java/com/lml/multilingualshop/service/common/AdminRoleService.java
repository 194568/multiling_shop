package com.lml.multilingualshop.service.common;

import com.lml.multilingualshop.pojo.entiy.AdminRole;

import java.util.List;

public interface AdminRoleService {
    void addBatchAdminRole (List<AdminRole> adminRoles);

    void updateAdminRoleByAid (List<AdminRole> adminRoles);

    void deleteAdminRoleByAid (Long aid);

    void deleteAdminRoleByRid (Long rid);
}
