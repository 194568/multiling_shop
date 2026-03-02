package com.lml.multilingualshop.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductTypeVO {
    private Long id;
    private String name;
    private int level;
    private Long parentId;

    private String nameEn;

    private Boolean hasChildren;
}
