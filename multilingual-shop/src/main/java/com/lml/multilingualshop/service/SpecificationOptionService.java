package com.lml.multilingualshop.service;

import com.lml.multilingualshop.pojo.entiy.SpecificationOption;

import java.util.List;

public interface SpecificationOptionService {
    void addBatchOption(List<SpecificationOption> options);

    void deleteOptionBySpecId(Long SpecId);

    List<SpecificationOption> findOptionBySpecId(Long SpecId);

    void deleteBatchOptionByIds(List<Long> ids);

    void updateOption(SpecificationOption options);

    void insertOption(SpecificationOption options);
}
