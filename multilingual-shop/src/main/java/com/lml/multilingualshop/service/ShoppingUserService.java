package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.pojo.entiy.ShoppingUser;

import java.util.Map;

public interface ShoppingUserService {
    public Map<String, Object> login(LoginDTO loginDTO);

    public ShoppingUser getUserInfoById(Long id);
}
