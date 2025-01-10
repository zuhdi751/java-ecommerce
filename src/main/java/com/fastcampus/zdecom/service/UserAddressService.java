package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.UserAddressRequest;
import com.fastcampus.zdecom.model.UserAddressResponse;

import java.util.List;

public interface UserAddressService {

    UserAddressResponse create(Long userId, UserAddressRequest request);

    List<UserAddressResponse> findByUserId(Long userId);

    UserAddressResponse findById(Long id);

    UserAddressResponse update(Long userId, Long addressId, UserAddressRequest request);

    void delete(Long userId, Long addressId);

    UserAddressResponse setDefaultAddress(Long userId, Long addressId);
}
