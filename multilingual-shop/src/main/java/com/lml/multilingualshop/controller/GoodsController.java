package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.dto.GoodsDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    @Autowired
    private GoodsService goodsService;

    /**
     * 获取商品列表
     */
    @RequestMapping("/getGoodsPage")
    public Result getGoodsPage(@RequestParam Integer pageNum,
                               @RequestParam Integer pageSize,
                               @RequestParam(required = false) String goodsName,
                               @RequestParam(required = false) String goodsNameEn,
                               @RequestParam(required = false) Integer isMarketable,
                               @RequestParam(required = false) Long productType3Id,
                               @RequestParam(required = false) Long brandId) {
        return Result.success(goodsService.getGoodsPage(pageNum, pageSize, goodsName,goodsNameEn, isMarketable, productType3Id, brandId));
    }
    /**
     * 获取图片详情
     */
    @RequestMapping("/getGoodsImages")
    public Result getGoodsImages(@RequestParam Long id) {
        return Result.success(goodsService.getGoodsImages(id));
    }
    /**
     * 获取商品详情
     */
    @RequestMapping("/getGoodsDetail")
    public Result getGoodsDetail(@RequestParam Long id){
        return Result.success(goodsService.getGoodsDetailById(id));
    }
    /**
     * 修改商品
     */
    @PostMapping("/updateGoods")
    public Result updateGoods(@RequestBody GoodsDTO goodsDTO) {
        goodsService.updateGoods(goodsDTO);
        return Result.success();
    }
    /**
     * 添加商品
     */
    @PostMapping("/addGoods")
    public Result addGoods(@RequestBody GoodsDTO goodsDTO) {
        goodsService.insertGoods(goodsDTO);
        return Result.success();
    }
    /**
     * 删除商品
     */
    @DeleteMapping("/deleteGoods")
    public Result deleteGoods(@RequestParam Long id) {
        goodsService.deleteGoods(id);
        return Result.success();
    }
    /**
     * 上下架商品
     */
    @PostMapping("/updateGoodsMarketable")
    public Result updateGoodsMarketable(@RequestParam Long id, @RequestParam Integer isMarketable) {
        goodsService.updateGoodsMarketable(id, isMarketable);
        return Result.success();
    }
}
