package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "return_item")
public class ReturnItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "return_record_id", nullable = false)
    private Long returnRecordId;
    
    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_sku_id", nullable = false)
    private Long productSkuId;
    
    @Column(name = "product_name")
    private String productName;
    
    @Column(name = "sku_spec")
    private String skuSpec;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "return_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal returnPrice;
    
    @Column(name = "return_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal returnAmount;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}
