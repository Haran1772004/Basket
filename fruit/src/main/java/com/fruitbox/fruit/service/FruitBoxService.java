package com.fruitbox.fruit.service;

import com.fruitbox.fruit.dto.request.CreateFruitBoxRequest;
import com.fruitbox.fruit.dto.request.UpdateFruitBoxRequest;
import com.fruitbox.fruit.dto.response.FruitBoxResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.entity.FruitBox;
import com.fruitbox.fruit.exception.BadRequestException;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.FruitBoxRepository;
import com.fruitbox.fruit.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for FruitBox management
 * Handles all business logic including caching and validation
 */
@Service
@Slf4j
@Transactional
public class FruitBoxService {

    @Autowired
    private FruitBoxRepository fruitBoxRepository;

    @Autowired
    private UserService userService;

    /**
     * Get all active fruit boxes with pagination (CACHED)
     */
    @Cacheable(value = Constants.CACHE_FRUIT_BOXES, key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public PagedResponse<FruitBoxResponse> getAllActiveFruitBoxes(Pageable pageable) {
        log.info("Fetching active fruit boxes - Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<FruitBox> page = fruitBoxRepository.findByIsActiveTrue(pageable);
        List<FruitBoxResponse> responses = page.getContent()
                .stream()
                .map(FruitBoxResponse::fromEntity)
                .collect(Collectors.toList());
        return PagedResponse.<FruitBoxResponse>builder()
                .content(responses)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .build();
    }

    /**
     * Get all fruit boxes (admin only) with pagination
     */
    public PagedResponse<FruitBoxResponse> getAllFruitBoxesAdmin(Pageable pageable) {
        log.info("Admin fetching all fruit boxes - Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<FruitBox> page = fruitBoxRepository.findAll(pageable);
        List<FruitBoxResponse> responses = page.getContent()
                .stream()
                .map(FruitBoxResponse::fromEntity)
                .collect(Collectors.toList());
        return PagedResponse.<FruitBoxResponse>builder()
                .content(responses)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .build();
    }

    /**
     * Get single fruit box by ID
     */
    public FruitBoxResponse getFruitBoxById(Long boxId) {
        log.info("Fetching fruit box with ID: {}", boxId);
        FruitBox fruitBox = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> {
                    log.warn("Fruit box not found with ID: {}", boxId);
                    return new ResourceNotFoundException("FruitBox", "id", boxId);
                });
        return FruitBoxResponse.fromEntity(fruitBox);
    }

    /**
     * Search fruit boxes by name with pagination
     */
    public PagedResponse<FruitBoxResponse> searchFruitBoxes(String searchTerm, Pageable pageable) {
        log.info("Searching fruit boxes with term: {}", searchTerm);
        Page<FruitBox> page = fruitBoxRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(searchTerm, pageable);
        List<FruitBoxResponse> responses = page.getContent()
                .stream()
                .map(FruitBoxResponse::fromEntity)
                .collect(Collectors.toList());
        return PagedResponse.<FruitBoxResponse>builder()
                .content(responses)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .build();
    }

    /**
     * Create new fruit box (admin only)
     */
    @CacheEvict(value = Constants.CACHE_FRUIT_BOXES, allEntries = true)
    public FruitBoxResponse createFruitBox(CreateFruitBoxRequest request) {
        log.info("Creating new fruit box: {}", request.getName());

        // Validate name is unique
        if (fruitBoxRepository.existsByNameIgnoreCase(request.getName())) {
            log.warn("Fruit box with name already exists: {}", request.getName());
            throw new BadRequestException("Fruit box with this name already exists");
        }

        // Get current user (admin)
        Long createdBy = getCurrentUserId();

        FruitBox fruitBox = FruitBox.builder()
                .name(request.getName())
                .description(request.getDescription())
                .contents(request.getContents())
                .pricePerUnit(request.getPricePerUnit())
                .quantityInStock(request.getQuantityInStock())
                .isActive(true)
                .createdBy(createdBy)
                .build();

        FruitBox saved = fruitBoxRepository.save(fruitBox);
        log.info("Fruit box created successfully with ID: {}", saved.getId());
        return FruitBoxResponse.fromEntity(saved);
    }

    /**
     * Update fruit box (admin only)
     */
    @CacheEvict(value = Constants.CACHE_FRUIT_BOXES, allEntries = true)
    public FruitBoxResponse updateFruitBox(Long boxId, UpdateFruitBoxRequest request) {
        log.info("Updating fruit box with ID: {}", boxId);

        FruitBox fruitBox = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> {
                    log.warn("Fruit box not found for update with ID: {}", boxId);
                    return new ResourceNotFoundException("FruitBox", "id", boxId);
                });

        // If name is being updated, check for uniqueness
        if (request.getName() != null && !request.getName().equalsIgnoreCase(fruitBox.getName())) {
            if (fruitBoxRepository.existsByNameIgnoreCase(request.getName())) {
                log.warn("Fruit box with name already exists: {}", request.getName());
                throw new BadRequestException("Fruit box with this name already exists");
            }
            fruitBox.setName(request.getName());
        }

        if (request.getDescription() != null) {
            fruitBox.setDescription(request.getDescription());
        }

        if (request.getContents() != null) {
            fruitBox.setContents(request.getContents());
        }

        if (request.getPricePerUnit() != null) {
            fruitBox.setPricePerUnit(request.getPricePerUnit());
        }

        if (request.getQuantityInStock() != null) {
            fruitBox.setQuantityInStock(request.getQuantityInStock());
        }

        if (request.getIsActive() != null) {
            fruitBox.setIsActive(request.getIsActive());
        }

        FruitBox updated = fruitBoxRepository.save(fruitBox);
        log.info("Fruit box updated successfully with ID: {}", boxId);
        return FruitBoxResponse.fromEntity(updated);
    }

    /**
     * Deactivate fruit box (admin only) - soft delete
     */
    @CacheEvict(value = Constants.CACHE_FRUIT_BOXES, allEntries = true)
    public void deactivateFruitBox(Long boxId) {
        log.info("Deactivating fruit box with ID: {}", boxId);

        FruitBox fruitBox = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> {
                    log.warn("Fruit box not found for deactivation with ID: {}", boxId);
                    return new ResourceNotFoundException("FruitBox", "id", boxId);
                });

        fruitBox.setIsActive(false);
        fruitBoxRepository.save(fruitBox);
        log.info("Fruit box deactivated successfully with ID: {}", boxId);
    }

    /**
     * Reactivate fruit box (admin only)
     */
    @CacheEvict(value = Constants.CACHE_FRUIT_BOXES, allEntries = true)
    public FruitBoxResponse reactivateFruitBox(Long boxId) {
        log.info("Reactivating fruit box with ID: {}", boxId);

        FruitBox fruitBox = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> {
                    log.warn("Fruit box not found for reactivation with ID: {}", boxId);
                    return new ResourceNotFoundException("FruitBox", "id", boxId);
                });

        fruitBox.setIsActive(true);
        FruitBox reactivated = fruitBoxRepository.save(fruitBox);
        log.info("Fruit box reactivated successfully with ID: {}", boxId);
        return FruitBoxResponse.fromEntity(reactivated);
    }

    /**
     * Get low stock fruit boxes (admin only)
     */
    public List<FruitBoxResponse> getLowStockBoxes(Integer threshold) {
        log.info("Fetching low stock fruit boxes with threshold: {}", threshold);
        List<FruitBox> lowStockBoxes = fruitBoxRepository.findLowStockBoxes(threshold);
        return lowStockBoxes.stream()
                .map(FruitBoxResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get current authenticated user ID
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            return userService.getUserByEmail(email).getId();
        } catch (Exception e) {
            log.warn("Could not get current user ID, defaulting to null");
            return null;
        }
    }
}