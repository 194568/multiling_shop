package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    private Long rid;
    private String roleName;
    private String roleDesc;

    private List<Permission> Permissions;
}
