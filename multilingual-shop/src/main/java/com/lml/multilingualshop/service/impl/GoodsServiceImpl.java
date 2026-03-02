package com.lml.multilingualshop.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lml.multilingualshop.dto.GoodsDTO;
import com.lml.multilingualshop.mapper.GoodsMapper;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.service.GoodsService;
import com.lml.multilingualshop.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    public PageInfo<GoodsVO> getGoodsPage(Integer pageNum, Integer pageSize, String goodsName, String goodsNameEn,Integer isMarketable,Long productType3Id,Long brandId) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsVO> list = goodsMapper.selectGoodsList(goodsName,goodsNameEn, isMarketable, productType3Id,brandId);

        return new PageInfo<>(list);
    }

    @Override
    public void updateGoods(GoodsDTO goodsDTO) {
        if (goodsDTO.getId() == null) {
            throw new BusException(Code.GOOD_NOT_EXIST);
        }

        goodsMapper.updateGoods(goodsDTO);

        goodsMapper.deleteImagesByGoodsId(goodsDTO.getId());
        if (goodsDTO.getImages() != null && !goodsDTO.getImages().isEmpty()) {
            goodsMapper.batchInsertImages(goodsDTO.getId(), goodsDTO.getImages());
        }

        goodsMapper.deleteOptionsByGoodsId(goodsDTO.getId());
        if (goodsDTO.getOptionIds() != null && !goodsDTO.getOptionIds().isEmpty()) {
            goodsMapper.batchInsertOptions(goodsDTO.getId(), goodsDTO.getOptionIds());
        }
    }

    @Override
    public List<GoodsVO.GoodsImageVO> getGoodsImages(Long goodsId) {
        return goodsMapper.selectImagesByGoodsId(goodsId);

    }

    @Override
    public GoodsVO getGoodsDetailById(Long id) {
        GoodsVO goodsVO = goodsMapper.selectGoodsById(id);

        List<GoodsVO.GoodsImageVO> images = goodsMapper.selectImagesByGoodsId(id);
        goodsVO.setImages(images);

        List<Long> optionIds = goodsMapper.selectOptionsByGoodsId(id);
        goodsVO.setOptionIds(optionIds);

        return goodsVO;
    }

    @Override
    public void insertGoods(GoodsDTO goodsDTO) {
        goodsMapper.insertGoods(goodsDTO);

        Long newGoodsId = goodsDTO.getId();
        List<GoodsDTO.GoodsImageDTO> images = goodsDTO.getImages();
        if (images != null && !images.isEmpty()) {
            goodsMapper.batchInsertImages(newGoodsId, images);
        }

        List<Long> optionIds = goodsDTO.getOptionIds();
        if (optionIds != null && !optionIds.isEmpty()) {
            goodsMapper.batchInsertOptions(newGoodsId, optionIds);
        }
    }

    @Override
    public void deleteGoods(Long id) {
        goodsMapper.deleteOptionsByGoodsId(id);
        goodsMapper.deleteImagesByGoodsId(id);
        goodsMapper.deleteGoods(id);
    }

    @Override
    public void updateGoodsMarketable(Long id,Integer isMarketable) {
        goodsMapper.updateGoodsMarketable(id, isMarketable);
    }


}
