package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SpecificationOptionMapper {
    void insertBatchOption(List<SpecificationOption> options);

    @Delete("delete from t_specification_option where specId = #{specId}")
    void deleteOptionBySpecId(Long specId);
    @Select("select * from t_specification_option where specId = #{specId}")
    List<SpecificationOption> selectOptionBySpecId(Long specId);

    void deleteBatchOptionById(List<Long> ids);

    @Update("update t_specification_option set optionName = #{optionName},optionNameEn = #{optionNameEn} where id = #{id}")
    void updateOption(SpecificationOption options);
    @Insert("insert into t_specification_option(specId,optionName,optionNameEn) values(#{specId},#{optionName},#{optionNameEn})")
    void insertOption(SpecificationOption options);
}
