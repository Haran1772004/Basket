package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.FruitBox;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for FruitBox entity
 * Provides database operations with pagination and custom queries
 */
@Repository
public interface FruitBoxRepository extends JpaRepository<FruitBox, Long> {

    /**
     * Find all active fruit boxes with pagination
     */
    Page<FruitBox> findByIsActiveTrue(Pageable pageable);

    /**
     * Find all fruit boxes (including inactive) with pagination
     */
    Page<FruitBox> findAll(Pageable pageable);

    /**
     * Search fruit boxes by name (case-insensitive) with pagination
     */
    Page<FruitBox> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * Find fruit boxes by name and active status
     */
    Page<FruitBox> findByNameContainingIgnoreCaseAndIsActiveTrue(String name, Pageable pageable);

    /**
     * Find all active fruit boxes
     */
    List<FruitBox> findByIsActiveTrue();

    /**
     * Check if a fruit box exists by name
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Get fruit box with name (case-insensitive)
     */
    Optional<FruitBox> findByNameIgnoreCase(String name);

    /**
     * Count active fruit boxes
     */
    long countByIsActiveTrue();

    /**
     * Find boxes with low stock (quantity <= threshold)
     */
    @Query("SELECT fb FROM FruitBox fb WHERE fb.quantityInStock <= :threshold AND fb.isActive = true")
    List<FruitBox> findLowStockBoxes(Integer threshold);
}
