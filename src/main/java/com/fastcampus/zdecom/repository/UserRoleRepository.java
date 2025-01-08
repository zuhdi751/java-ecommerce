package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRole.UserRoleId> {

    void deleteByIdUserId(Long userId);
}
