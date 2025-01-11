package com.fastcampus.zdecom.service;

import com.fastcampus.zdecom.entity.Order;
import com.fastcampus.zdecom.model.PaymentNotification;
import com.fastcampus.zdecom.model.PaymentResponse;

public interface PaymentService {

    PaymentResponse create(Order order);

    PaymentResponse findByPaymentId(String paymentId);

    boolean verifyByPaymentId(String paymentId);

    void handleNotification(PaymentNotification paymentNotification);
}
