package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.UserNotFoundException;
import com.fastcampus.zdecom.entity.Role;
import com.fastcampus.zdecom.entity.User;
import com.fastcampus.zdecom.model.UserInfo;
import com.fastcampus.zdecom.repository.RoleRepository;
import com.fastcampus.zdecom.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserDetailsImpl implements UserDetailsService {

    private UserRepository userRepository;
    private RoleRepository roleRepository;

    public UserDetailsImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByKeyword(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        List<Role> roles = roleRepository.findByUserId(user.getUserId());

        return UserInfo.builder()
                .roles(roles)
                .user(user)
                .build();
    }
}
