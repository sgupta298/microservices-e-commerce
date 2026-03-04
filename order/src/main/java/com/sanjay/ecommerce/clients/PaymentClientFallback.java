package com.sanjay.ecommerce.clients;

import com.sanjay.ecommerce.dto.PaymentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaymentClientFallback implements PaymentClient {

    @Override
    public Integer requestOrderPayment(PaymentRequest paymentRequest) {
        log.error("Circuit breaker activated for payment service. Order reference: {}",
                  paymentRequest.orderReference());
        return null;
    }
}
