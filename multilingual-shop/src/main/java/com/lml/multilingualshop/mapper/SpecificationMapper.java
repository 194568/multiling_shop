package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.SpecificationDTO;
import com.lml.multilingualshop.pojo.entiy.Specification;
import com.lml.multilingualshop.pojo.entiy.SpecificationOption;
import com.lml.multilingualshop.vo.SpecificationVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SpecificationMapper {
    List<SpecificationVO>  selectAll();

    void insertSpecification(Specification specification);

    @Delete("delete from t_specification where id = #{id}")
    void deleteById(Long id);

    @Update("update t_specification set specName = #{specName},specNameEn = #{specNameEn}, productTypeId = #{productTypeId} where id = #{id}")
    void updateSpecification(SpecificationDTO specificationDTO);

    List<SpecificationVO> selectAll(Long productTypeId);

}
