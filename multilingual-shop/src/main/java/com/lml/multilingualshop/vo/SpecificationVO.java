package com.lml.multilingualshop.vo;

import com.lml.multilingualshop.pojo.entiy.ProductType;
import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecificationVO {
    private Long id;
    private String specName;
    private Long productTypeId;
    private String productTypeName;

    private String specNameEn; // 规格名称(英文)
    private String productTypeNameEn;// 商品类型名称(英文)

    List<SpecificationOption> options;
}
