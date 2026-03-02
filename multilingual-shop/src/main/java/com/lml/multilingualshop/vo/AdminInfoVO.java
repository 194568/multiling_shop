package com.lml.multilingualshop.vo;

import lombok.Data;

import java.util.List;

@Data
public class AdminInfoVO {
    private String id;
    private String name;
    private String nickName;
    private String avatar;
    List<String> roles;
    List<String> permissions;
}
