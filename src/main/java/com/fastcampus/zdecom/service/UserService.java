package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.UserRegisterRequest;
import com.fastcampus.zdecom.model.UserResponse;
import com.fastcampus.zdecom.model.UserUpdateRequest;

public interface UserService {

    UserResponse register(UserRegisterRequest registerRequest);
    UserResponse findById(Long id);
    UserResponse findByKeyword(String keyword);
    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
