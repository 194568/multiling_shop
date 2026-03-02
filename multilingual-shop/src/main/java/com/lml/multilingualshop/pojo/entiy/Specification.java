package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Specification {
    private Long id;
    private String specName;
    private Long productTypeId;

    private String specNameEn; // 规格名称(英文)
}
