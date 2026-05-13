package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);
    
    Page<User> findByRole(User.UserRole role, Pageable pageable);
    Page<User> findByStatus(User.UserStatus status, Pageable pageable);
    
    // ENUM updates here
    long countByRole(User.UserRole role);
    List<User> findByRole(User.UserRole role);
}