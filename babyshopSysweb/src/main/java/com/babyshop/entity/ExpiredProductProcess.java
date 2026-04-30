package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "expired_product_process")
public class ExpiredProductProcess {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "process_no", length = 50, unique = true)
    private String processNo;
    
    @Column(name = "expired_product_id", nullable = false)
    private Long expiredProductId;
    
    @Column(name = "batch_id", nullable = false)
    private Long batchId;
    
    @Column(name = "product_sku_id", nullable = false)
    private Long productSkuId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", length = 200)
    private String productName;
    
    @Column(name = "sku_spec", length = 200)
    private String skuSpec;
    
    @Column(name = "batch_no", length = 100)
    private String batchNo;
    
    @Column(name = "process_type")
    private Integer processType;
    
    @Column(name = "process_type_name", length = 50)
    private String processTypeName;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "cost_price", precision = 10, scale = 2)
    private BigDecimal costPrice;
    
    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost;
    
    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;
    
    @Column(name = "supplier", length = 200)
    private String supplier;
    
    @Column(name = "supplier_contact", length = 200)
    private String supplierContact;
    
    @Column(name = "process_date")
    private LocalDate processDate;
    
    @Column(name = "operator_id")
    private Long operatorId;
    
    @Column(name = "operator_name", length = 100)
    private String operatorName;
    
    @Column(name = "status")
    private Integer status;
    
    @Column(name = "is_imported")
    private Integer isImported;
    
    @Column(name = "import_batch_no", length = 100)
    private String importBatchNo;
    
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
