package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.mapper.BrandMapper;
import com.lml.multilingualshop.pojo.entiy.Brand;
import com.lml.multilingualshop.service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class BrandServiceImpl  implements BrandService {

    @Autowired
    private BrandMapper brandMapper;

    @Override
    public List<Brand> findBrandAll() {
        return brandMapper.selectAll();
    }

    @Override
    public void addBrand(Brand brand) {
        brandMapper.addBrand(brand);
    }

    @Override
    public void updateBrand(Brand brand) {
        brandMapper.updateBrand(brand);
    }

    @Override
    public void deleteBrand(Long id) {
        brandMapper.deleteBrand(id);
    }
}
