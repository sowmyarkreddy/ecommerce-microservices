package com.ecommerce.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class InventoryResponse {

    private Long productId;

    private boolean inStock;
}