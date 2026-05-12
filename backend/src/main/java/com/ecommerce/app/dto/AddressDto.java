package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class AddressDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateRequest {
        private String label;
        @NotBlank private String fullName;
        @NotBlank private String phone;
        @NotBlank private String addressLine1;
        private String addressLine2;
        @NotBlank private String city;
        @NotBlank private String state;
        @NotBlank private String postalCode;
        private String country = "India";
        private boolean isDefault;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddressResponse {
        private Long id;
        private String label;
        private String fullName;
        private String phone;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private boolean isDefault;
    }
}
