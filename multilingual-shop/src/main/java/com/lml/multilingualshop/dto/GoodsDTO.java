package com.lml.multilingualshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsDTO {
    private Long id;
    private String goodsName;
    private String caption;
    private BigDecimal price;
    private Long brandId;
    private Long productType1Id;
    private Long productType2Id;
    private Long productType3Id;
    private String headerPic;
    private String introduction;
    private Integer isMarketable;

    private String goodsNameEn;
    private String captionEn;
    private String introductionEn;

    private List<GoodsImageDTO> images;
    private List<Long> optionIds;

    @Data
    public static class GoodsImageDTO {
        private String imageTitle;
        private String imageUrl;
    }
}
