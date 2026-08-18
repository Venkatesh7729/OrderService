package com.example.orderservice.service;

import com.example.orderservice.dto.OrderDto;
import com.example.orderservice.dto.UserDto;
import com.example.orderservice.entity.Order;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.exception.UserServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final RestClient restClient;

    @Value("${user-service.base-url}")
    private String userServiceBaseUrl;

    @Value("${payment-service.base-url}")
    private String paymentServiceBaseUrl;
    private final Map<Long, Order> orders = Map.of(
            1001L, new Order(
                    1001L,
                    1L,
                    "Laptop",
                    55000
            ),
            1002L, new Order(
                    1002L,
                    2L,
                    "Mobile Phone",
                    25000
            ),
            1003L, new Order(
                    1003L,
                    3L,
                    "Headphones",
                    3000
            )
    );

    public OrderDto getOrderById(Long orderId) {

        Order order = orders.get(orderId);

        if (order == null) {
            throw new OrderNotFoundException(
                    "Order not found with id: " + orderId
            );
        }

        UserDto user = restClient
                .get()
                .uri(userServiceBaseUrl + "/api/users/" + order.getUserId())
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new UserServiceException(
                                    "User not found with id: "
                                            + order.getUserId()
                            );
                        }
                )
                .onStatus(
                        HttpStatusCode::is5xxServerError,
                        (request, response) -> {
                            throw new UserServiceException(
                                    "User Service is currently unavailable"
                            );
                        }
                )
                .body(UserDto.class);

        return new OrderDto(
                order.getOrderId(),
                order.getProduct(),
                order.getAmount(),
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }


}