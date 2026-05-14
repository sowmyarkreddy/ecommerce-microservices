package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.InventoryResponse;
import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.dto.ProductResponse;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository,
                        RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    public Order placeOrder(OrderRequest request) {

        String productServiceUrl =
                "http://localhost:8082/api/products/" + request.getProductId();

        ProductResponse product =
                restTemplate.getForObject(
                        productServiceUrl,
                        ProductResponse.class
                );

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

//        if (product.getQuantity() < request.getQuantity()) {
//            throw new RuntimeException("Insufficient stock");
//        }
        String inventoryUrl =
                "http://localhost:8084/api/inventory/check?productId="
                        + request.getProductId()
                        + "&quantity="
                        + request.getQuantity();

        InventoryResponse inventoryResponse =
                restTemplate.getForObject(
                        inventoryUrl,
                        InventoryResponse.class
                );

        if (inventoryResponse == null ||
                !inventoryResponse.isInStock()) {

            throw new RuntimeException("Product out of stock");
        }

        Order order = new Order();

        order.setProductId(product.getId());
        order.setQuantity(request.getQuantity());

        double total =
                product.getPrice() * request.getQuantity();

        order.setTotalPrice(total);

        return orderRepository.save(order);
    }
}