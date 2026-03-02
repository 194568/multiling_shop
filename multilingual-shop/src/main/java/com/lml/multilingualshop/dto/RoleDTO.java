package com.lml.multilingualshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO {
    private Long rid;
    private String roleName;
    private String roleDesc;
    private List<Long> permissionIds;
}
