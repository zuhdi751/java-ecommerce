package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.UserInfo;

public interface JWTService {

    String generateToken(UserInfo userInfo);
    boolean validateToken(String token);
    String getUsernameFromToken(String token);

}
