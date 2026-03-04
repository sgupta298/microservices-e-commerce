package com.sanjay.ecommerce.clients;

import com.sanjay.ecommerce.dto.PurchaseRequest;
import com.sanjay.ecommerce.dto.PurchaseResponse;
import com.sanjay.ecommerce.exception.BusinessException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductClient {
    @Value("${application.config.product-url}")
    private String productUrl;
    private final RestTemplate restTemplate;

    @CircuitBreaker(name = "productService", fallbackMethod = "purchaseProductFallback")
    public List<PurchaseResponse> purchaseProduct(List<PurchaseRequest> requestBody){
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<List<PurchaseRequest>> requestEntity = new HttpEntity<>(requestBody,headers);
        ParameterizedTypeReference<List<PurchaseResponse>> responseType =
                new ParameterizedTypeReference<>() {};
        ResponseEntity<List<PurchaseResponse>> responseEntity = restTemplate.exchange(productUrl + "/purchase", HttpMethod.POST, requestEntity, responseType);
        if(responseEntity.getStatusCode().isError()){
            throw new BusinessException("An error occurred while processing the products purchase : " + responseEntity.getStatusCode());
        }
        return responseEntity.getBody();
    }

    private List<PurchaseResponse> purchaseProductFallback(List<PurchaseRequest> requestBody, Exception exception) {
        log.error("Circuit breaker activated for product service. Error: {}", exception.getMessage());
        throw new BusinessException("Product service is currently unavailable. Please try again later.");
    }
}
