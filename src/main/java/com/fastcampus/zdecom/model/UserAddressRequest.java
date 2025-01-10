package com.fastcampus.zdecom.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserAddressRequest {

    @NotBlank(message = "Street name is required")
    @Size(max = 100, message = "Address must be a least 100 characters")
    private String addressName;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "Street address must be bellow 100 characters")
    private String streetAddress;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be bellow 100 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "City must be bellow 100 characters")
    private String state;

    @NotBlank(message = "postal code is required")
    @Size(max = 20, message = "Postal code must be bellow 100 characters")
    private String postalCode;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must be bellow 100 characters")
    private String country;

    private boolean isDefault;

}
