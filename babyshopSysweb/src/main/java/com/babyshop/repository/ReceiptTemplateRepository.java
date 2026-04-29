package com.babyshop.repository;

import com.babyshop.entity.ReceiptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiptTemplateRepository extends JpaRepository<ReceiptTemplate, Long> {
    
    List<ReceiptTemplate> findByTemplateType(Integer templateType);
    
    List<ReceiptTemplate> findByStatus(Integer status);
    
    Optional<ReceiptTemplate> findByTemplateTypeAndIsDefault(Integer templateType, Integer isDefault);
}
