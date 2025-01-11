package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.common.errors.ForbiddenAccessException;
import com.fastcampus.zdecom.common.errors.ResourceNotFoundException;
import com.fastcampus.zdecom.entity.UserAddress;
import com.fastcampus.zdecom.model.UserAddressRequest;
import com.fastcampus.zdecom.model.UserAddressResponse;
import com.fastcampus.zdecom.repository.UserAddressRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressRepository userAddressRepository;

    @Override
    @Transactional
    public UserAddressResponse create(Long userId, UserAddressRequest request) {
        UserAddress newAddress = UserAddress.builder()
                .userId(userId)
                .addressName(request.getAddressName())
                .streetAddress(request.getStreetAddress())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .isDefault(request.isDefault())
                .build();

        if (request.isDefault()) {
            Optional<UserAddress> existingDefault = userAddressRepository.findByUserIdAndIsDefaultTrue(userId);
            existingDefault.ifPresent(address -> {
                address.setIsDefault(false);
                userAddressRepository.save(address);
            });
        }

        UserAddress savedUserAddress = userAddressRepository.save(newAddress);

        return UserAddressResponse.fromUserAddress(savedUserAddress);
    }

    @Override
    public List<UserAddressResponse> findByUserId(Long userId) {
        List<UserAddress> addresses = userAddressRepository.findByUserId(userId);
        return addresses.stream()
                .map(UserAddressResponse::fromUserAddress)
                .toList();
    }

    @Override
    public UserAddressResponse findById(Long id) {
        UserAddress userAddress = userAddressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));

        return UserAddressResponse.fromUserAddress(userAddress);
    }

    @Override
    @Transactional
    public UserAddressResponse update(Long userId, Long addressId, UserAddressRequest request) {
        UserAddress existingAddress = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        if (!existingAddress.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("Address does not belong to this user");
        }

        UserAddress updateAddress = UserAddress.builder()
                .userAddressId(existingAddress.getUserAddressId())
                .addressName(request.getAddressName())
                .streetAddress(request.getStreetAddress())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .isDefault(request.isDefault())
                .build();

        if (request.isDefault() && !existingAddress.getIsDefault()) {
            Optional<UserAddress> existingDefault = userAddressRepository
                    .findByUserIdAndIsDefaultTrue(existingAddress.getUserId());
            existingDefault.ifPresent(address -> {
                address.setIsDefault(false);
                userAddressRepository.save(address);
            });
        }

        UserAddress savedAddress = userAddressRepository.save(updateAddress);

        return UserAddressResponse.fromUserAddress(savedAddress);
    }

    @Override
    public void delete(Long userId, Long addressId) {
        UserAddress existingAddress = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        if (!existingAddress.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("Address does not belong to this user");
        }

        userAddressRepository.delete(existingAddress);

        if (existingAddress.getIsDefault()) {
            List<UserAddress> remainingAddresses = userAddressRepository.findByUserId(existingAddress.getUserId());
            if (!remainingAddresses.isEmpty()) {
                UserAddress newDefaultAddress = remainingAddresses.getFirst();
                newDefaultAddress.setIsDefault(true);

                userAddressRepository.save(newDefaultAddress);
            }
        }
    }

    @Override
    @Transactional
    public UserAddressResponse setDefaultAddress(Long userId, Long addressId) {
        UserAddress existingAddress = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        if (!existingAddress.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("Address does not belong to this user");
        }

        Optional<UserAddress> existingDefault = userAddressRepository
                .findByUserIdAndIsDefaultTrue(existingAddress.getUserId());
        existingDefault.ifPresent(address -> {
            address.setIsDefault(false);
            userAddressRepository.save(address);
        });

        existingAddress.setIsDefault(true);

        UserAddress userAddress = userAddressRepository.save(existingAddress);

        return UserAddressResponse.fromUserAddress(userAddress);
    }
}
