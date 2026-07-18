package com.bank.account.client;

import com.bank.account.client.dto.CustomerResponse;
import com.bank.account.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class CustomerServiceClient {

    private final RestTemplate restTemplate;

    public CustomerServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CustomerResponse getCustomer(Long customerId) {

        String url = "http://localhost:8081/api/v1/customers/" + customerId;

        try {
            return restTemplate.getForObject(url, CustomerResponse.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResourceNotFoundException(
                    "Customer with ID " + customerId + " not found");
        }
    }
}