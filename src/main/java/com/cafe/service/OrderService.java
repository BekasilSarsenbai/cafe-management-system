package com.cafe.service;

import com.cafe.dto.OrderCreateDTO;
import com.cafe.dto.OrderDTO;
import com.cafe.dto.OrderItemCreateDTO;
import com.cafe.dto.OrderItemDTO;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.model.MenuItem;
import com.cafe.model.Order;
import com.cafe.model.OrderItem;
import com.cafe.model.User;
import com.cafe.repository.MenuItemRepository;
import com.cafe.repository.OrderRepository;
import com.cafe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        log.debug("Fetching order id={}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return toDTO(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUser(Long userId) {
        log.debug("Fetching orders by userId={}", userId);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return orderRepository.findByUserId(userId).stream().map(this::toDTO).toList();
    }

    public OrderDTO createOrder(OrderCreateDTO dto) {
        log.info("Creating order for userId={}", dto.getUserId());
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + dto.getUserId()));

        Order order = Order.builder()
                .user(user)
                .status("PENDING")
                .deliveryAddress(dto.getDeliveryAddress())
                .orderItems(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemCreateDTO itemDto : dto.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDto.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found with id: " + itemDto.getMenuItemId()));

            BigDecimal unitPrice = menuItem.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            total = total.add(lineTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(unitPrice)
                    .build();

            order.getOrderItems().add(orderItem);
        }

        order.setTotalPrice(total);

        return toDTO(orderRepository.save(order));
    }

    public OrderDTO updateOrderStatus(Long id, String status) {
        log.info("Updating order id={} status to {}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        order.setStatus(status);
        return toDTO(orderRepository.save(order));
    }

    public void cancelOrder(Long id) {
        log.info("Cancelling order id={}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    private OrderDTO toDTO(Order order) {
        List<OrderItemDTO> items = order.getOrderItems().stream()
                .map(this::toItemDTO)
                .toList();

        return new OrderDTO(
                order.getId(),
                order.getUser() != null ? order.getUser().getId() : null,
                order.getUser() != null ? order.getUser().getName() : null,
                order.getStatus(),
                order.getTotalPrice(),
                order.getDeliveryAddress(),
                order.getCreatedAt(),
                items
        );
    }

    private OrderItemDTO toItemDTO(OrderItem item) {
        return new OrderItemDTO(
                item.getId(),
                item.getMenuItem() != null ? item.getMenuItem().getId() : null,
                item.getMenuItem() != null ? item.getMenuItem().getName() : null,
                item.getQuantity(),
                item.getUnitPrice()
        );
    }
}
