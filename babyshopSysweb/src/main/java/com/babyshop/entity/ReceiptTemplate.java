package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "receipt_template")
public class ReceiptTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "template_name", nullable = false)
    private String templateName;
    
    @Column(name = "template_type")
    private Integer templateType;
    
    @Column(name = "header_text", columnDefinition = "TEXT")
    private String headerText;
    
    @Column(name = "footer_text", columnDefinition = "TEXT")
    private String footerText;
    
    @Column(name = "show_qrcode")
    private Integer showQrcode;
    
    @Column(name = "qrcode_url")
    private String qrcodeUrl;
    
    @Column(name = "is_default")
    private Integer isDefault;
    
    @Column(name = "status")
    private Integer status;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
