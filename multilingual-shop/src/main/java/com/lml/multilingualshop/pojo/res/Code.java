package com.lml.multilingualshop.pojo.res;

public enum Code {
    SUCCESS(200, "成功"),
    ERROR(500, "失败"),
    LOGIN_FAIL(400, "用户名或密码错误"),
    UN_USER(401, "用户不存在"),
    ILLEGAL_LONGIN(411,"非法登录"),
    USERNAME_NULL(402, "用户名不能为空"),
    PASSWORD_NULL(403, "密码不能为空"),
    USER_EXIST(404, "用户已存在"),
    ADMIN_NULL(405, "获取不到用户信息"),
    ROLE_EXIST(406, "角色已存在"),
    PRODUCT_TYPE_EXIST(407, "该父级分类下已存在同名分类，请更换名称！"),
    PRODUCT_TYPE_HAS_CHILDREN(408, "该分类下有子级分类，请先删除子级分类！"),

    UPLOAD_FAIL(409, "上传失败，请选择文件"),

    GOOD_NOT_EXIST(410, "商品不存在"),
    CART_NUM_ERROR(412, "商品数量不能小于1"),

    ORDER_NOT_EXIST(413, "订单不存在");
    ;


    public final int code;
    public final String msg;

    Code(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
