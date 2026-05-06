package com.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String status;
    private BigDecimal totalPrice;
    private String deliveryAddress;
    private LocalDateTime createdAt;
    private List<OrderItemDTO> items;
}
