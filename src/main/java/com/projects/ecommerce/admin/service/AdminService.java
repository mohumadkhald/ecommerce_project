package com.projects.ecommerce.admin.service;

import com.projects.ecommerce.admin.dto.DashboardStatsDto;
import com.projects.ecommerce.order.model.OrderStatus;
import com.projects.ecommerce.order.repostiory.OrderRepository;
import com.projects.ecommerce.product.repository.CategoryRepository;
import com.projects.ecommerce.product.repository.ProductRepository;
import com.projects.ecommerce.user.repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdminService {

    private final UserRepo userRepo;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CategoryRepository categoryRepository;

    public DashboardStatsDto getDashboardStats() {
        Long totalUsers = userRepo.count();
        Long totalProducts = productRepository.count();
        Long totalOrders = orderRepository.count();
        Long totalCategories = categoryRepository.count();

        // Calculate total revenue from completed orders
        Double totalRevenue = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(order -> order.getTotalPrice() != null ? order.getTotalPrice() : 0)
                .sum();

        Long pendingOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.PENDING)
                .count();

        Long completedOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .count();

        Long cancelledOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.CANCELED)
                .count();

        return DashboardStatsDto.builder()
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalCategories(totalCategories)
                .totalRevenue(totalRevenue)
                .pendingOrders(pendingOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .build();
    }
}
