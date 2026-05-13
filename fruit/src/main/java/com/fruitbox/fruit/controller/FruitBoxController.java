package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.request.CreateFruitBoxRequest;
import com.fruitbox.fruit.dto.request.UpdateFruitBoxRequest;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.FruitBoxResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.service.FruitBoxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fruit-boxes")
public class FruitBoxController {

    @Autowired
    private FruitBoxService fruitBoxService;

    // Public endpoint - list active boxes with pagination
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<FruitBoxResponse>>> listActiveBoxes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        PagedResponse<FruitBoxResponse> response = fruitBoxService.getAllActiveFruitBoxes(pageable);
        return ResponseEntity.ok(ApiResponse.success("Active fruit boxes retrieved", response));
    }

    // Public endpoint - get single box by id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> getBox(@PathVariable Long id) {
        FruitBoxResponse response = fruitBoxService.getFruitBoxById(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box retrieved", response));
    }

    // Search active boxes
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<FruitBoxResponse>>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        PagedResponse<FruitBoxResponse> response = fruitBoxService.searchFruitBoxes(q, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    // Admin - create new box
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<FruitBoxResponse>> createBox(@Valid @RequestBody CreateFruitBoxRequest request) {
        FruitBoxResponse created = fruitBoxService.createFruitBox(request);
        return ResponseEntity.ok(ApiResponse.success("Fruit box created", created));
    }

    // Admin - list all boxes with pagination
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<PagedResponse<FruitBoxResponse>>> listAllForAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        PagedResponse<FruitBoxResponse> response = fruitBoxService.getAllFruitBoxesAdmin(pageable);
        return ResponseEntity.ok(ApiResponse.success("All fruit boxes retrieved", response));
    }

    // Admin - update box
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> updateBox(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFruitBoxRequest request) {

        FruitBoxResponse updated = fruitBoxService.updateFruitBox(id, request);
        return ResponseEntity.ok(ApiResponse.success("Fruit box updated", updated));
    }

    // Admin - deactivate (soft delete)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<String>> deactivateBox(@PathVariable Long id) {
        fruitBoxService.deactivateFruitBox(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box deactivated", null));
    }

    // Admin - reactivate
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/reactivate")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> reactivateBox(@PathVariable Long id) {
        FruitBoxResponse resp = fruitBoxService.reactivateFruitBox(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box reactivated", resp));
    }

    // Admin - low stock
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/low-stock")
    public ResponseEntity<ApiResponse<List<FruitBoxResponse>>> lowStock(@RequestParam(defaultValue = "5") Integer threshold) {
        List<FruitBoxResponse> resp = fruitBoxService.getLowStockBoxes(threshold);
        return ResponseEntity.ok(ApiResponse.success("Low stock boxes retrieved", resp));
    }
}