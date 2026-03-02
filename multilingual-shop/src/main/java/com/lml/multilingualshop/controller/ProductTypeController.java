package com.lml.multilingualshop.controller;

import com.github.pagehelper.PageInfo;
import com.lml.multilingualshop.dto.ProductTypeDTO;
import com.lml.multilingualshop.pojo.entiy.ProductType;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.ProductTypeService;
import com.lml.multilingualshop.vo.ProductTypeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productType")
public class ProductTypeController {
    @Autowired
    private ProductTypeService productTypeService;

    @RequestMapping("/findAll")
    public Result findAll(){
        List<ProductTypeDTO> productTypes = productTypeService.findAll();
        return Result.success(productTypes);
    }
    /**
    商品一级分类分页
     */
    @RequestMapping("/findProductTypePage")
    public Result findProductTypePage(@RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<ProductTypeVO> productTypes = productTypeService.findProductTypePage(pageNum, pageSize);
        return Result.success(productTypes);
    }
    /**
     * 点击按钮查询所有子分类
     */
    @RequestMapping("/findListChildrenByParentId")
    public Result findListChildrenByParentId(@RequestParam Long parentId){
        List<ProductTypeVO> children = productTypeService.findListChildrenByParentId(parentId);
        return Result.success(children);
    }
    /**
     * 搜索
     */
    @RequestMapping("/search")
    public Result search(@RequestParam String name, @RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<ProductTypeVO> searchName = productTypeService.searchByName(name, pageNum, pageSize);
        return Result.success(searchName);
    }
    /**
     * 修改商品分类
     */
    @PostMapping("/updateProductType")
    public Result UpdateProductType(@RequestBody ProductType productType){
        productTypeService.updateProductType(productType);
        return Result.success();
    }
    /**
     * 查询等级(商品分类子级下拉展示)
     */
    @RequestMapping("/selectByLevel")
    public Result selectByLevel(@RequestParam Integer level){
        List<ProductTypeVO> levelList = productTypeService.selectByLevel(level);
        return Result.success(levelList);
    }
    /**
     * 删除商品分类
     */
    @DeleteMapping("/deleteProductType")
    public Result deleteProductType(@RequestParam Long id){
        productTypeService.deleteProductType(id);
        return Result.success();
    }
    /**
     * 添加商品分类
     */
    @PostMapping("/addProductType")
    public Result addProductType(@RequestBody ProductType productType){
        productTypeService.addProductType(productType);
        return Result.success();
    }
}
