package com.babyshop.repository;

import com.babyshop.entity.SpecDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecDefinitionRepository extends JpaRepository<SpecDefinition, Long> {
    
    List<SpecDefinition> findByProductId(Long productId);
}
