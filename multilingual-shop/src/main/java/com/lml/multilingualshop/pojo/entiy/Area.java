package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Area {
    private String id;
    private String area;
    private String cityId;

    private String areaEn; // 区域名称(英文)
}
