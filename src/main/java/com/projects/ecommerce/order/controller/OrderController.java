package com.projects.ecommerce.order.controller;

import com.projects.ecommerce.order.dto.OrderRequest;
import com.projects.ecommerce.order.model.OrderStatus;
import com.projects.ecommerce.order.model.OrderStatusUpdateRequest;
import com.projects.ecommerce.order.dto.OrderDto;
import com.projects.ecommerce.order.dto.OrderDtoAdmin;
import com.projects.ecommerce.order.service.OrderService;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
@Tag(name = "Orders", description = "Order management APIs")
public class OrderController {

    private OrderService orderService;
    private UserService userService;

    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates an order from the user's cart")
    public ResponseEntity<OrderDto> createOrder(@RequestHeader("Authorization") String jwtToken,
                                                @Valid @RequestBody OrderRequest orderRequest,
                                                @RequestParam(required = false) boolean removeNotFoundStock,
                                                @RequestParam(required = false) boolean take
    ) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        OrderDto order = orderService.createOrder(userId, orderRequest.getPaymentInfo(), orderRequest.getAddress(), removeNotFoundStock, take);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "Update order status", description = "Updates the status of an existing order")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable Integer orderId, 
                                                  @RequestBody OrderStatusUpdateRequest statusUpdateRequest) {
        orderService.updateOrderStatus(orderId, statusUpdateRequest.getStatus());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID", description = "Retrieves a specific order by its ID")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Integer orderId) {
        OrderDto order = orderService.findById(orderId);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "Delete order", description = "Deletes an order by its ID")
    public ResponseEntity<String> deleteOrder(@PathVariable Integer orderId) {
        orderService.deleteById(orderId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user")
    @Operation(summary = "Get user's orders", description = "Retrieves all orders for the authenticated user with pagination")
    public ResponseEntity<Page<OrderDto>> getOrdersByUserId(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) OrderStatus status) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        Page<OrderDto> orders = orderService.findByUserId(userId, page, pageSize, status);
        return ResponseEntity.ok(orders);
    }

    @GetMapping
    @Operation(summary = "Get all orders", description = "Retrieves all orders with pagination (Admin only)")
    public ResponseEntity<Page<OrderDtoAdmin>> getAllOrders(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) OrderStatus status) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        Page<OrderDtoAdmin> orders = orderService.findAll(page, pageSize, status);
        return ResponseEntity.ok(orders);
    }
}
