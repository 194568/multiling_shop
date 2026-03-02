package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.dto.SpecificationDTO;
import com.lml.multilingualshop.mapper.SpecificationMapper;
import com.lml.multilingualshop.pojo.entiy.Specification;
import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import com.lml.multilingualshop.service.SpecificationOptionService;
import com.lml.multilingualshop.service.SpecificationService;
import com.lml.multilingualshop.vo.SpecificationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class SpecificationServiceImpl implements SpecificationService {

    @Autowired
    private SpecificationMapper specificationMapper;
    @Autowired
    private SpecificationOptionService specificationOptionService;

    @Override
    public List<SpecificationVO> findAll() {
        return specificationMapper.selectAll() ;
    }

    @Override
    public void addSpecification(SpecificationDTO specificationDTO) {
        Specification specification = new Specification();
        specification.setSpecName(specificationDTO.getSpecName());
        specification.setSpecNameEn(specificationDTO.getSpecNameEn());
        specification.setProductTypeId(specificationDTO.getProductTypeId());
        specificationMapper.insertSpecification(specification);

        Long newSpecId = specification.getId();
        if (specificationDTO.getOptions() != null){
            List<SpecificationOption> options = specificationDTO.getOptions().stream().map(specificationOptions -> {
                SpecificationOption option = new SpecificationOption();
                option.setOptionName(specificationOptions.getOptionName());
                option.setOptionNameEn(specificationOptions.getOptionNameEn());
                option.setSpecId(newSpecId);
                return option;
            }).toList();
            specificationOptionService.addBatchOption(options);
        }

    }

    @Override
    public void deleteSpecification(Long id) {
        specificationOptionService.deleteOptionBySpecId(id);
        specificationMapper.deleteById(id);
    }

    @Override
    public void updateSpecification(SpecificationDTO specificationDTO) {

        specificationMapper.updateSpecification(specificationDTO);

        List<SpecificationOption> incomingOptions = specificationDTO.getOptions();
        List<SpecificationOption> existingOptions = specificationOptionService.findOptionBySpecId(specificationDTO.getId());

        // 提取前端传过来的所有有效的选项 ID
        List<Long> incomingOptionIds = incomingOptions.stream()
                .map(SpecificationOption::getId)
                .filter(Objects::nonNull)
                .toList();

        List<Long> deleteOptionIds = existingOptions.stream()
                .map(SpecificationOption::getId)
                .filter(id -> !incomingOptionIds.contains(id))
                .toList();

        if (!deleteOptionIds.isEmpty()){
            specificationOptionService.deleteBatchOptionByIds(deleteOptionIds);
        }

        for (SpecificationOption incomingOption : incomingOptions){
            if (incomingOption.getId() == null){
                // 如果没有 ID，说明是用户在修改页面点击“+新增选项”加出来的数据
                incomingOption.setSpecId(specificationDTO.getId());
                specificationOptionService.insertOption(incomingOption);
            }else {
                // 如果有 ID，说明是原有的选项，直接更新名字
                specificationOptionService.updateOption(incomingOption);
            }
        }

    }

    @Override
    public List<SpecificationVO> findByProductTypeId(Long productTypeId) {
       return specificationMapper.selectAll(productTypeId);
    }

}
