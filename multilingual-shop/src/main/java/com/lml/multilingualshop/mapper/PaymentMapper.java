package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.Payment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PaymentMapper {

    void insert(Payment payment);
}
