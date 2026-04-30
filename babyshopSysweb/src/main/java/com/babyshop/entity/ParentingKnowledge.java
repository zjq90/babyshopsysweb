package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("parenting_knowledge")
public class ParentingKnowledge extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String title;
    private String category;
    private Integer suitableStartAge;
    private Integer suitableEndAge;
    private String content;
    private String summary;
    private String image;
    private String source;
    private Integer viewCount;
    private Integer sort;
    private Integer status;
}
