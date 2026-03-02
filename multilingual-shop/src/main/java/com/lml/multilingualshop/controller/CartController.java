package com.lml.multilingualshop.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.dto.CartGoodsDTO;
import com.lml.multilingualshop.pojo.entiy.CartGoods;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.CartGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@SaCheckLogin
public class CartController {
    @Autowired
    private CartGoodsService cartGoodsService;

    private Long getCurrentUserId() {
        String loginIdStr = StpUtil.getLoginIdAsString();
        return Long.parseLong(loginIdStr.replace("CUser_", ""));
    }
    /**
     * 加入购物车
     */
    @PostMapping("/addCart")
    public Result addToCart(@RequestBody CartGoodsDTO cartGoodsDTO) {

        String loginIdStr = StpUtil.getLoginIdAsString();

        Long currentUserId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        cartGoodsDTO.setUserId(currentUserId);

        cartGoodsService.addCartGoods(cartGoodsDTO);
        return Result.success();
    }

    /**
     * 1. 获取我的购物车列表
     */
    @GetMapping("/listCart")
    public Result getCartList() {
        Long userId = getCurrentUserId();
        List<CartGoods> list = cartGoodsService.getCartList(userId);
        return Result.success(list);
    }

    /**
     * 2. 修改购物车商品数量
     */
    @PostMapping("/updateNumCart")
    public Result updateNum(@RequestParam Long id, @RequestParam Integer num) {
        Long userId = getCurrentUserId();
        cartGoodsService.updateNum(id, num, userId);
        return Result.success("修改成功");
    }

    /**
     * 3. 删除购物车商品
     */
    @DeleteMapping("/deleteCart")
    public Result deleteCartItem(@RequestParam Long id) {
        Long userId = getCurrentUserId();
        cartGoodsService.deleteCartItem(id, userId);
        return Result.success("删除成功");
    }
}
