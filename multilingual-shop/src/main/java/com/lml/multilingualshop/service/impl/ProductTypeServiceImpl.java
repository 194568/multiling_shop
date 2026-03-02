package com.lml.multilingualshop.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lml.multilingualshop.dto.ProductTypeDTO;
import com.lml.multilingualshop.mapper.ProductTypeMapper;
import com.lml.multilingualshop.pojo.entiy.ProductType;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.service.ProductTypeService;
import com.lml.multilingualshop.vo.ProductTypeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductTypeServiceImpl implements ProductTypeService {
    @Autowired
    private ProductTypeMapper productTypeMapper;

    @Override
    public List<ProductTypeDTO> findAll() {
        List<ProductType> allProductTypes = productTypeMapper.selectAll() ;
        // 转换成DTO
        List<ProductTypeDTO> productTypeDTOS = allProductTypes.stream().map(productType -> {
            ProductTypeDTO productTypeDTO = new ProductTypeDTO();
            BeanUtils.copyProperties(productType,productTypeDTO);
            return productTypeDTO;
        }).toList();
        //组装树形结构
        List<ProductTypeDTO> productTypeTree = productTypeDTOS.stream()
                .filter(productTypeDTO -> productTypeDTO.getParentId() == 0L)
                .map(root -> {
                    root.setChildren(getChildren(root,productTypeDTOS));
                    return root;
                })
                .toList();
        return productTypeTree;

    }


    private List<ProductTypeDTO> getChildren(ProductTypeDTO root, List<ProductTypeDTO> productTypeDTOS) {
        List<ProductTypeDTO> children = productTypeDTOS.stream()
                .filter(productTypeDTO -> productTypeDTO.getParentId().equals(root.getId()))
                .map(child -> {
                    child.setChildren(getChildren(child,productTypeDTOS));
                    return child;
                })
                .toList();
                return children.isEmpty()?null:children;
    }


    @Override
    public PageInfo<ProductTypeVO> findProductTypePage(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        //查询一级分类
        List<ProductType> productTypes = productTypeMapper.selectByParentId(0L);
        PageInfo<ProductType> pageInfo = new PageInfo<>(productTypes);
        List<ProductTypeVO> voList = productTypes.stream().map(productType -> {
            ProductTypeVO vo = new ProductTypeVO();
            BeanUtils.copyProperties(productType,vo);

            int childCount = productTypeMapper.countByParentId(productType.getId());
            vo.setHasChildren(childCount > 0);
            return vo;
        }).toList() ;
        //组装数据
        PageInfo<ProductTypeVO> voPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo,voPageInfo);
        voPageInfo.setList(voList);
        return voPageInfo;
    }

    @Override
    public List<ProductTypeVO> findListChildrenByParentId(Long ParentId) {
        List<ProductType> children = productTypeMapper.selectByParentId(ParentId);
        //组装子级分类信息
        return  children.stream().map(productType -> {
            ProductTypeVO vo = new ProductTypeVO();
            BeanUtils.copyProperties(productType,vo);
            int childCount = productTypeMapper.countByParentId(productType.getId());
            vo.setHasChildren(childCount > 0);
            return vo;
        }).toList();

    }

    @Override
    public PageInfo<ProductTypeVO> searchByName(String name, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);

        List<ProductType> searchProductTypes = productTypeMapper.selectByLikeName(name);
        List<ProductTypeVO> voList = searchProductTypes.stream().map(productType -> {
            ProductTypeVO vo = new ProductTypeVO();
            BeanUtils.copyProperties(productType,vo);
            vo.setHasChildren(false);
            return vo;
        }).toList();

        PageInfo<ProductType> pageInfo = new PageInfo<>(searchProductTypes);
        PageInfo<ProductTypeVO> voPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo,voPageInfo);
        voPageInfo.setList(voList);

        return voPageInfo;
    }

    @Override
    public void updateProductType(ProductType productType) {
        ProductType existProductTypes = productTypeMapper.selectByNameAndParentId(productType.getName(),productType.getParentId());
        if (existProductTypes != null && !existProductTypes.getId().equals(productType.getId())){
            throw new BusException(Code.PRODUCT_TYPE_EXIST);
        }
        productTypeMapper.update(productType);
    }

    @Override
    public List<ProductTypeVO> selectByLevel(Integer level) {
        List<ProductType> levelList = productTypeMapper.selectByLevel(level);
        return levelList.stream().map(productType -> {
            ProductTypeVO vo = new ProductTypeVO();
            BeanUtils.copyProperties(productType,vo);
            return vo;
        }).toList();

    }

    @Override
    public void deleteProductType(Long id) {
        int childCount = productTypeMapper.countByParentId(id);
        if (childCount > 0){
            throw new BusException(Code.PRODUCT_TYPE_HAS_CHILDREN);
        }
        productTypeMapper.delete(id);
    }

    @Override
    public void addProductType(ProductType productType) {
        ProductType existProductTypes = productTypeMapper.selectByNameAndParentId(productType.getName(),productType.getParentId());
        if (existProductTypes != null && !existProductTypes.getId().equals(productType.getId())){
            throw new BusException(Code.PRODUCT_TYPE_EXIST);
        }
        productTypeMapper.insert(productType);
    }



}
