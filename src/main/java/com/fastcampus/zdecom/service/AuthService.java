package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.AuthRequest;
import com.fastcampus.zdecom.model.UserInfo;

public interface AuthService {

    UserInfo authenticate(AuthRequest authRequest);
}
