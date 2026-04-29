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
@Table(name = "member")
public class Member {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "member_no", nullable = false, unique = true)
    private String memberNo;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "phone")
    private String phone;
    
    @Column(name = "gender")
    private Integer gender;
    
    @Column(name = "birthday")
    private LocalDate birthday;
    
    @Column(name = "balance", precision = 10, scale = 2)
    private BigDecimal balance;
    
    @Column(name = "points")
    private Integer points;
    
    @Column(name = "level")
    private Integer level;
    
    @Column(name = "status")
    private Integer status;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
