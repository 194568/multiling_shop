package com.lml.multilingualshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductTypeDTO {
    private Long id;
    private String name;
    private int level;
    private Long parentId;

    private String nameEn;

    private List<ProductTypeDTO> children;
    private Boolean hasChildren;
}
