package com.babyshop.repository;

import com.babyshop.entity.SpecValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecValueRepository extends JpaRepository<SpecValue, Long> {
    
    List<SpecValue> findBySpecDefId(Long specDefId);
}
