package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.ProductType;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductTypeMapper {

    @Select("select * from t_product_type")
    List<ProductType> selectAll();

    @Select("select * from t_product_type where parentId = #{parentId}")
    List<ProductType> selectByParentId(Long parentId);
    @Select("select count(*) from t_product_type where parentId = #{parentId}")
    int countByParentId(Long parentId);

    @Select("select * from t_product_type where name like concat('%',#{name},'%')")
    List<ProductType> selectByLikeName(String name);

    @Update("update t_product_type set name = #{name},parentId = #{parentId} where id = #{id}")
    void update(ProductType productType);
    @Select("select * from t_product_type where level = #{level}")
    List<ProductType> selectByLevel(Integer level);

    @Select("select * from t_product_type where name = #{name} and parentId = #{parentId}")
    ProductType selectByNameAndParentId(String name,Long parentId);

    @Delete("delete from t_product_type where id = #{id}")
    void delete(Long id);

    @Insert("insert into t_product_type(name,level,parentId) values(#{name},#{level},#{parentId})")
    void insert(ProductType productType);
}
