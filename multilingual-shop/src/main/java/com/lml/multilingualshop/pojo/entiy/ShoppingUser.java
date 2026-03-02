package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShoppingUser {
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String nickName;
    private String name;
    private String status;
    private String headPic;
    private String sex;

    private String nickNameEn; // 昵称(英文)
    private String nameEn;     // 真实姓名(英文)
    private String sexEn;      // 性别(英文)
}
