package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.dto.OrderSubmitDTO;
import com.lml.multilingualshop.pojo.entiy.Orders;
import com.lml.multilingualshop.vo.OrdersVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrdersMapper {

    void insertOrder(Orders orders);

    List<Orders> selectByUserId(Long userId);

    void updateStatus(String id, String status);

    @Select("SELECT * FROM t_orders WHERE id = #{id}")
    Orders selectById(String id);

}
