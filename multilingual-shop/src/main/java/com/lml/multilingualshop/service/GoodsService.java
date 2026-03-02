package com.lml.multilingualshop.service;

import com.github.pagehelper.PageInfo;
import com.lml.multilingualshop.dto.GoodsDTO;
import com.lml.multilingualshop.vo.GoodsVO;

import java.util.List;

public interface GoodsService {
     PageInfo<GoodsVO> getGoodsPage(Integer pageNum, Integer pageSize, String goodsName,String goodsNameEn ,Integer isMarketable,Long productType3Id,Long brandId);

     void updateGoods(GoodsDTO goodsDTO);

     List<GoodsVO.GoodsImageVO> getGoodsImages(Long goodsId);

     GoodsVO getGoodsDetailById(Long id);

     void insertGoods(GoodsDTO goodsDTO);

     void deleteGoods(Long id);

     void updateGoodsMarketable(Long id,Integer isMarketable);

}
