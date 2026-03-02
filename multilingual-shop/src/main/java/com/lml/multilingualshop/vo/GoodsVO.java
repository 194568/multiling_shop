package com.lml.multilingualshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsVO {
    private Long id;
    private String goodsName;
    private String caption;
    private BigDecimal price;
    private Long brandId;
    private String brandName;
    private Long productType1Id;
    private Long productType2Id;
    private Long productType3Id;
    private String productTypeName;
    private String headerPic;
    private Integer isMarketable;
    private String introduction;

    private String goodsNameEn;
    private String captionEn;
    private String introductionEn;

    private List<GoodsImageVO> images;
    private List<Long> optionIds;
    @Data
    public static class GoodsImageVO {
        private Long id;
        private Long goodsId;
        private String imageUrl;
        private String imageTitle;
    }
}
