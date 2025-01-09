package com.fastcampus.zdecom.repository;

import com.fastcampus.zdecom.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    List<UserAddressRepository> findByUserId(Long userId);

    Optional<UserAddressRepository> findByUserIdAndIsDefaultTrue(Long userId);

    @Modifying
    @Query(value = """
            UPDATE user_addresses SET is_default = false
            WHERE user_id = :userId
            """, nativeQuery = true)
    void resetUserDefaultAddress(Long userId);

    @Modifying
    @Query(value = """
            UPDATE user_addresses SET is_default = true
            WHERE user_address_id = :addressId
            """, nativeQuery = true)
    void setDefaultAddress(Long addressId);
}
