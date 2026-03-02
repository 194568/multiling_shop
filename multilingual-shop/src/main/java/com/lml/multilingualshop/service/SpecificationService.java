package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.SpecificationDTO;
import com.lml.multilingualshop.vo.SpecificationVO;

import java.util.List;

public interface SpecificationService {
    List<SpecificationVO> findAll();

    void addSpecification(SpecificationDTO specificationDTO);

    void deleteSpecification(Long id);

    void updateSpecification(SpecificationDTO specificationDTO);

    List<SpecificationVO> findByProductTypeId(Long productTypeId);
}
