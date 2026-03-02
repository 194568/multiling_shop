package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.GoodsDTO;
import com.lml.multilingualshop.vo.GoodsVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GoodsMapper {

    List<GoodsVO> selectGoodsList(String goodsName,String goodsNameEn, Integer isMarketable,Long productType3Id, Long brandId);

    int updateGoods(GoodsDTO dto);

    @Delete("DELETE FROM t_goods_image WHERE goodsId = #{goodsId}")
    int deleteImagesByGoodsId(Long goodsId);

    @Delete("DELETE FROM t_goods_specification_option WHERE gid = #{goodsId}")
    int deleteOptionsByGoodsId(Long goodsId);

    int batchInsertImages(Long goodsId, List<GoodsDTO.GoodsImageDTO> images);
    int batchInsertOptions(Long goodsId, List<Long> optionIds);

    @Select("SELECT * FROM t_goods_image WHERE goodsId = #{goodsId}")
    List<GoodsVO.GoodsImageVO> selectImagesByGoodsId(Long goodsId);

    @Select("SELECT optionId FROM t_goods_specification_option WHERE gid = #{goodsId}")
    List<Long> selectOptionsByGoodsId(Long goodsId);

    void insertGoods(GoodsDTO goodsDTO);

    @Delete("DELETE FROM t_goods WHERE id = #{id}")
    void deleteGoods(Long id);

    @Update("UPDATE t_goods SET isMarketable = #{isMarketable} WHERE id = #{id}")
    void updateGoodsMarketable(Long id, Integer isMarketable);

    GoodsVO selectGoodsById(Long id);
}
