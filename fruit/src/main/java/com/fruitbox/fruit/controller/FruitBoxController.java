package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.request.CreateFruitBoxRequest;
import com.fruitbox.fruit.dto.request.UpdateFruitBoxRequest;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.FruitBoxResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.service.FruitBoxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Fruit Boxes", description = "Fruit box catalog and management endpoints")
public class FruitBoxController {

    @Autowired
    private FruitBoxService fruitBoxService;

    // Public endpoint - list active boxes with pagination
    @GetMapping
    @Operation(summary = "List active fruit boxes", description = "Retrieve paginated list of active fruit boxes available for purchase")
    public ResponseEntity<ApiResponse<PagedResponse<FruitBoxResponse>>> listActiveBoxes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        PagedResponse<FruitBoxResponse> response = fruitBoxService.getAllActiveFruitBoxes(pageable);
        return ResponseEntity.ok(ApiResponse.success("Active fruit boxes retrieved", response));
    }

    // Search active boxes - MUST come before /{id} to avoid route conflict
    @GetMapping("/search")
    @Operation(summary = "Search fruit boxes", description = "Search active fruit boxes by name with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<FruitBoxResponse>>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        PagedResponse<FruitBoxResponse> response = fruitBoxService.searchFruitBoxes(q, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search results", response));
    }

    // Public endpoint - get single box by id
    @GetMapping("/{id}")
    @Operation(summary = "Get fruit box by ID", description = "Retrieve detailed information about a specific fruit box")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> getBox(@PathVariable Long id) {
        FruitBoxResponse response = fruitBoxService.getFruitBoxById(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box retrieved", response));
    }

    // Admin - create new box
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create new fruit box", description = "Create a new fruit box (Admin only)")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> createBox(@Valid @RequestBody CreateFruitBoxRequest request) {
        FruitBoxResponse created = fruitBoxService.createFruitBox(request);
        return ResponseEntity.ok(ApiResponse.success("Fruit box created", created));
    }

    // Admin - list all boxes with pagination
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    @Operation(summary = "Get all fruit boxes", description = "Retrieve all fruit boxes including inactive ones (Admin only)")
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
    @Operation(summary = "Update fruit box", description = "Update an existing fruit box (Admin only)")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> updateBox(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFruitBoxRequest request) {

        FruitBoxResponse updated = fruitBoxService.updateFruitBox(id, request);
        return ResponseEntity.ok(ApiResponse.success("Fruit box updated", updated));
    }

    // Admin - deactivate (soft delete)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate fruit box", description = "Deactivate a fruit box by soft delete (Admin only)")
    public ResponseEntity<ApiResponse<String>> deactivateBox(@PathVariable Long id) {
        fruitBoxService.deactivateFruitBox(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box deactivated", null));
    }

    // Admin - reactivate
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/reactivate")
    @Operation(summary = "Reactivate fruit box", description = "Reactivate a previously deactivated fruit box (Admin only)")
    public ResponseEntity<ApiResponse<FruitBoxResponse>> reactivateBox(@PathVariable Long id) {
        FruitBoxResponse resp = fruitBoxService.reactivateFruitBox(id);
        return ResponseEntity.ok(ApiResponse.success("Fruit box reactivated", resp));
    }

    // Admin - low stock
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/low-stock")
    @Operation(summary = "Get low stock fruit boxes", description = "Retrieve fruit boxes with stock below threshold (Admin only)")
    public ResponseEntity<ApiResponse<List<FruitBoxResponse>>> lowStock(@RequestParam(defaultValue = "5") Integer threshold) {
        List<FruitBoxResponse> resp = fruitBoxService.getLowStockBoxes(threshold);
        return ResponseEntity.ok(ApiResponse.success("Low stock boxes retrieved", resp));
    }
}