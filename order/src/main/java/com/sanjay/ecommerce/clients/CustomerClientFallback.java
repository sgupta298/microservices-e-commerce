package com.sanjay.ecommerce.clients;

import com.sanjay.ecommerce.dto.CustomerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
public class CustomerClientFallback implements CustomerClient {

    @Override
    public Optional<CustomerResponse> findCustomerById(String customerId) {
        log.error("Circuit breaker activated for customer service. Customer ID: {}", customerId);
        return Optional.empty();
    }
}
