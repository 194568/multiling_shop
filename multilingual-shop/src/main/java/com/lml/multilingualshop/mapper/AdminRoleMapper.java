package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.AdminRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AdminRoleMapper {
    void batchInsertAdminRoles(List<AdminRole> adminRoles);

    @Delete("delete from t_admin_role where aid=#{aid}")
    void deleteAdminRoleByAid(Long aid);
    @Delete("delete from t_admin_role where rid= #{rid}")
    void deleteAdminRoleByRid(Long rid);
}
