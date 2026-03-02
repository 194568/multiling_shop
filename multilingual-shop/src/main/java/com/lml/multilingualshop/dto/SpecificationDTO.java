package com.lml.multilingualshop.dto;

import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecificationDTO {
    private Long id;
    private String specName;
    private Long productTypeId;

    private String specNameEn; // 规格名称(英文)
    private List<SpecificationOption> Options;
}
