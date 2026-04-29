package com.babyshop.repository;

import com.babyshop.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {
    
    Optional<SystemConfig> findByConfigKey(String configKey);
    
    List<SystemConfig> findByConfigCategory(String category);
    
    List<SystemConfig> findByConfigCategoryAndStatus(String category, Integer status);
    
    List<SystemConfig> findByStatus(Integer status);
    
    boolean existsByConfigKey(String configKey);
}
