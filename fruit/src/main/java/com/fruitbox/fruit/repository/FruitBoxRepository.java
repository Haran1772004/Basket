package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.FruitBox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FruitBoxRepository extends JpaRepository<FruitBox, Long> {
    List<FruitBox> findByIsActiveTrue();
    List<FruitBox> findByNameContainingIgnoreCase(String name);
}
