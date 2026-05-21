package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.dto.response.UserSummaryResponse;
import com.fruitbox.fruit.dto.response.UserDetailResponse;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Users", description = "Admin user management")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<UserSummaryResponse>>> getCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<User> users = userRepository.findByRole(User.UserRole.CUSTOMER, pageable);
        return ResponseEntity.ok(ApiResponse.success("Customers retrieved",
                PagedResponse.from(users.map(UserSummaryResponse::fromEntity))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserDetails(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElse(null);
        
        if (user == null || user.getRole() != User.UserRole.CUSTOMER) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Customer not found", "NOT_FOUND"));
        }
        
        return ResponseEntity.ok(ApiResponse.success("Customer details retrieved",
                UserDetailResponse.fromEntity(user)));
    }
}
