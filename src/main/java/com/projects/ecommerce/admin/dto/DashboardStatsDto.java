package com.projects.ecommerce.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private Long totalCategories;
    private Double totalRevenue;
    private Long pendingOrders;
    private Long completedOrders;
    private Long cancelledOrders;
}
