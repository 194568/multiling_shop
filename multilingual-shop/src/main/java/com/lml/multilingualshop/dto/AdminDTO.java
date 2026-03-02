package com.lml.multilingualshop.dto;

import com.lml.multilingualshop.pojo.entiy.Role;
import lombok.Data;

import java.util.List;

@Data
public class AdminDTO {
    private Long aid;
    private String username;
    private String password;
    private List<Long> roleIds;
}
