package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    private Long id;
    private Long userId;
    private String provinceName;
    private String cityName;
    private String areaName;
    private String mobile;
    private String address;
    private String contact;
    private String zipCode;

    private String provinceNameEn; // 省(英文)
    private String cityNameEn;     // 市(英文)
    private String areaNameEn;     // 县/区(英文)
    private String addressEn;      // 详细地址(英文)
    private String contactEn;      // 联系人(英文)
}
