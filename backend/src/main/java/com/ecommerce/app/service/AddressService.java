package com.ecommerce.app.service;

import com.ecommerce.app.dto.AddressDto;
import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    @Transactional
    public AddressDto.AddressResponse createAddress(Long userId, AddressDto.CreateRequest request) {
        if (request.isDefault()) {
            addressRepository.clearDefaultForUser(userId);
        }
        Address address = Address.builder()
                .user(User.builder().id(userId).build())
                .label(request.getLabel()).fullName(request.getFullName()).phone(request.getPhone())
                .addressLine1(request.getAddressLine1()).addressLine2(request.getAddressLine2())
                .city(request.getCity()).state(request.getState()).postalCode(request.getPostalCode())
                .country(request.getCountry() != null ? request.getCountry() : "India")
                .isDefault(request.isDefault())
                .build();
        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    @Transactional
    public AddressDto.AddressResponse updateAddress(Long userId, Long addressId, AddressDto.CreateRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", addressId));
        if (request.isDefault()) addressRepository.clearDefaultForUser(userId);
        address.setLabel(request.getLabel()); address.setFullName(request.getFullName()); address.setPhone(request.getPhone());
        address.setAddressLine1(request.getAddressLine1()); address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity()); address.setState(request.getState()); address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry() != null ? request.getCountry() : address.getCountry());
        address.setDefault(request.isDefault());
        return mapToResponse(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", addressId));
        addressRepository.delete(address);
    }

    public List<AddressDto.AddressResponse> getUserAddresses(Long userId) {
        return addressRepository.findByUserId(userId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private AddressDto.AddressResponse mapToResponse(Address a) {
        return AddressDto.AddressResponse.builder()
                .id(a.getId()).label(a.getLabel()).fullName(a.getFullName()).phone(a.getPhone())
                .addressLine1(a.getAddressLine1()).addressLine2(a.getAddressLine2())
                .city(a.getCity()).state(a.getState()).postalCode(a.getPostalCode()).country(a.getCountry())
                .isDefault(a.isDefault()).build();
    }
}
