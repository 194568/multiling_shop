package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.mapper.SpecificationOptionMapper;
import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import com.lml.multilingualshop.service.SpecificationOptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpecificationOptionServiceImpl implements SpecificationOptionService {

    @Autowired
    private SpecificationOptionMapper specificationOptionMapper;

    @Override
    public void addBatchOption(List<SpecificationOption> options) {
        specificationOptionMapper.insertBatchOption(options);
    }

    @Override
    public void deleteOptionBySpecId(Long SpecId) {
        specificationOptionMapper.deleteOptionBySpecId(SpecId);
    }

    @Override
    public List<SpecificationOption> findOptionBySpecId(Long SpecId) {
        return specificationOptionMapper.selectOptionBySpecId(SpecId);
    }

    @Override
    public void deleteBatchOptionByIds(List<Long> ids) {
        specificationOptionMapper.deleteBatchOptionById(ids);
    }

    @Override
    public void updateOption(SpecificationOption options) {
        specificationOptionMapper.updateOption(options);
    }

    @Override
    public void insertOption(SpecificationOption options) {
        specificationOptionMapper.insertOption(options);
    }


}
