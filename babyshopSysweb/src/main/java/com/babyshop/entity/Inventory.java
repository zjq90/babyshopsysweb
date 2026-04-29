package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inventory")
public class Inventory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_sku_id", nullable = false)
    private Long productSkuId;
    
    @Column(name = "batch_id", nullable = false)
    private Long batchId;
    
    @Column(name = "warehouse_id")
    private Long warehouseId;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "locked_quantity")
    private Integer lockedQuantity;
    
    @Column(name = "min_quantity")
    private Integer minQuantity;
    
    @Column(name = "max_quantity")
    private Integer maxQuantity;
    
    @Column(name = "status")
    private Integer status;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
