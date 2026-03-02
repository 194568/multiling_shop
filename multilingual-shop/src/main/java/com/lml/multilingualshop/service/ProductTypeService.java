package com.lml.multilingualshop.service;

import com.github.pagehelper.PageInfo;
import com.lml.multilingualshop.dto.ProductTypeDTO;
import com.lml.multilingualshop.pojo.entiy.ProductType;
import com.lml.multilingualshop.vo.ProductTypeVO;

import java.util.List;

public interface ProductTypeService {
    List<ProductTypeDTO> findAll();

    PageInfo<ProductTypeVO> findProductTypePage(int pageNum, int pageSize);

    List<ProductTypeVO> findListChildrenByParentId(Long ParentId);

    PageInfo<ProductTypeVO> searchByName(String name, int pageNum, int pageSize);

    void updateProductType(ProductType ProductType);

    List<ProductTypeVO> selectByLevel(Integer level);

    void deleteProductType(Long id);

    void addProductType(ProductType productType);

}
