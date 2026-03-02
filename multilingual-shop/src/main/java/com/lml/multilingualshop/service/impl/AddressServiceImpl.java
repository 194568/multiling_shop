package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.mapper.AddressMapper;
import com.lml.multilingualshop.pojo.entiy.Address;
import com.lml.multilingualshop.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public List<Address> getAddressListByUserId(Long userId) {
        return addressMapper.getAddressListByUserId(userId);
    }

    @Override
    public void addAddress(Address address) {
        addressMapper.addAddress(address);
    }
}
