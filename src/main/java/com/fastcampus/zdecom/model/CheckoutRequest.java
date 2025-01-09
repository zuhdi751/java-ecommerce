package com.fastcampus.zdecom.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CheckoutRequest {

    private Long userId;

    @NotEmpty(message = "selectedCartItems must not be empty")
    @Size(min = 1, message = "At least 1 cart item must be selected")
    private List<Long> selectedCartItemIds;

    @NotNull(message = "user address id is required")
    private Long userAddressId;
}
