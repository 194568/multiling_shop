package com.lml.multilingualshop.service;

import com.lml.multilingualshop.pojo.entiy.Address;

import java.util.List;

public interface AddressService {
    List<Address> getAddressListByUserId(Long userId);
    void addAddress(Address address);
}
