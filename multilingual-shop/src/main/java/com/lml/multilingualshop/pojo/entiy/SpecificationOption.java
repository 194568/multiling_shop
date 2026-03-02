package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecificationOption {
    private Long id;
    private String optionName;
    private Long specId;

    private String optionNameEn; // 规格项名称(英文)
}
