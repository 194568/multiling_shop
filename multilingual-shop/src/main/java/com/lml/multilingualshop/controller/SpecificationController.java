package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.dto.SpecificationDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.SpecificationService;
import com.lml.multilingualshop.vo.SpecificationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Specification")
public class SpecificationController {

    @Autowired
    private SpecificationService specificationService;

    /**
     * 查询所有规格项
     */
    @RequestMapping("/findAll")
    public Result findAll(){
        List<SpecificationVO> specificationVOList = specificationService.findAll();
        return Result.success(specificationVOList);
    }
    /**
     * 根据商品类型ID查询规格项
     */
    @RequestMapping("/findByProductTypeId")
    public Result findByProductTypeId(@RequestParam Long productTypeId){
        List<SpecificationVO> specificationVOList = specificationService.findByProductTypeId(productTypeId);
        return Result.success(specificationVOList);
    }

    /**
     * 添加规格项
     */
    @PostMapping("/addSpecification")
    public Result addSpecification(@RequestBody SpecificationDTO specificationDTO){
        specificationService.addSpecification(specificationDTO);
        return Result.success(null);
    }
    /**
     * 删除规格项
     */
    @DeleteMapping("/deleteSpecification")
    public Result deleteSpecification(@RequestParam Long id){
        specificationService.deleteSpecification(id);
        return Result.success(null);
    }
    /**
     * 修改规格项
     */
    @PostMapping("/updateSpecification")
    public Result updateSpecification(@RequestBody SpecificationDTO specificationDTO){
        specificationService.updateSpecification(specificationDTO);
        return Result.success(null);
    }

}
