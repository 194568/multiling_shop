package com.lml.multilingualshop.service;

import com.lml.multilingualshop.pojo.entiy.Brand;

import java.util.List;

public interface BrandService {
    List<Brand> findBrandAll();
    void addBrand(Brand brand);
    void updateBrand(Brand brand);
    void deleteBrand(Long id);
}
