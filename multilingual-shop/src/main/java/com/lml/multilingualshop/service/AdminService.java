package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.AdminDTO;
import com.lml.multilingualshop.vo.AdminInfoVO;
import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.pojo.entiy.Admin;
import com.lml.multilingualshop.pojo.res.Result;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface AdminService {

    Map<String, String> Login(LoginDTO loginDTO);

    Admin findById(Long aid);

    AdminInfoVO getAdminInfo(AdminInfoVO adminInfoVO);

    List<Admin> findAdminAll();

    List<Admin> findRPAll();
    @Transactional
    void addAdmin(AdminDTO adminDTO);
    @Transactional
    void updateAdmin(AdminDTO adminDTO);
    @Transactional
    void deleteAdmin(Long aid);
}
