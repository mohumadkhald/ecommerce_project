package com.projects.ecommerce.admin;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projects.ecommerce.admin.dto.DashboardStatsDto;
import com.projects.ecommerce.admin.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Component
@RestController
@EnableMethodSecurity
@AllArgsConstructor
@Tag(name = "Admin", description = "Admin dashboard APIs")
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/test")
    @JsonIgnore
    @Operation(summary = "Test admin access", description = "Tests if the user has admin access")
    public ResponseEntity<String> sayHey(){
        return ResponseEntity.ok("Hey admin");
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard stats", description = "Retrieves dashboard statistics for the admin")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        DashboardStatsDto stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
}
