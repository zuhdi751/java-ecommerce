package com.fastcampus.zdecom.controller;

import com.fastcampus.zdecom.model.PaymentNotification;
import com.fastcampus.zdecom.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final PaymentService paymentService;

    // localhost:5000/webhook/xendit
    @PostMapping("/xendit")
    public ResponseEntity<String> handleXenditNotification(
            @RequestBody PaymentNotification paymentNotification
    ) {
        paymentService.handleNotification(paymentNotification);
        return ResponseEntity.ok("OK");
    }
}
