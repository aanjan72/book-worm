package com.bookworm.user.service;

import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.user.dto.AddressRequest;
import com.bookworm.user.dto.AddressResponse;
import com.bookworm.user.dto.UserResponse;
import com.bookworm.user.entity.Address;
import com.bookworm.user.entity.User;
import com.bookworm.user.repository.AddressRepository;
import com.bookworm.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        User user = findUser(userId);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(UUID userId) {
        return addressRepository.findByUserIdAndDeletedAtIsNull(userId)
                .stream().map(this::toAddressResponse).toList();
    }

    @Transactional
    public AddressResponse addAddress(UUID userId, AddressRequest request) {
        User user = findUser(userId);

        // If new default, clear existing default
        if (request.isDefaultAddress()) {
            addressRepository.findByUserIdAndDefaultAddressTrueAndDeletedAtIsNull(userId)
                    .ifPresent(a -> { a.setDefaultAddress(false); addressRepository.save(a); });
        }

        Address address = Address.builder()
                .user(user)
                .label(request.getLabel())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .phone(request.getPhone())
                .email(request.getEmail())
                .defaultAddress(request.isDefaultAddress())
                .build();

        return toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(UUID userId, UUID addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserIdAndDeletedAtIsNull(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));

        if (request.isDefaultAddress() && !address.isDefaultAddress()) {
            addressRepository.findByUserIdAndDefaultAddressTrueAndDeletedAtIsNull(userId)
                    .ifPresent(a -> { a.setDefaultAddress(false); addressRepository.save(a); });
        }

        address.setLabel(request.getLabel());
        address.setFirstName(request.getFirstName());
        address.setLastName(request.getLastName());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setPhone(request.getPhone());
        address.setEmail(request.getEmail());
        address.setDefaultAddress(request.isDefaultAddress());

        return toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        Address address = addressRepository.findByIdAndUserIdAndDeletedAtIsNull(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
        address.softDelete();
        addressRepository.save(address);
    }

    private User findUser(UUID userId) {
        return userRepository.findActiveById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }

    private AddressResponse toAddressResponse(Address a) {
        return AddressResponse.builder()
                .id(a.getId())
                .label(a.getLabel())
                .firstName(a.getFirstName())
                .lastName(a.getLastName())
                .addressLine1(a.getAddressLine1())
                .addressLine2(a.getAddressLine2())
                .city(a.getCity())
                .state(a.getState())
                .postalCode(a.getPostalCode())
                .country(a.getCountry())
                .phone(a.getPhone())
                .email(a.getEmail())
                .defaultAddress(a.isDefaultAddress())
                .build();
    }
}
