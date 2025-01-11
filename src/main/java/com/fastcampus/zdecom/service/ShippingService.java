package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.model.ShippingOrderRequest;
import com.fastcampus.zdecom.model.ShippingOrderResponse;
import com.fastcampus.zdecom.model.ShippingRateRequest;
import com.fastcampus.zdecom.model.ShippingRateResponse;

import java.math.BigDecimal;

public interface ShippingService {

    ShippingRateResponse calculateShippingRate(ShippingRateRequest request);
    ShippingOrderResponse createShippingOrder(ShippingOrderRequest request);
    String generateAwbNumber(Long orderId);
    BigDecimal calculateTotalWeight(Long orderId);
}
