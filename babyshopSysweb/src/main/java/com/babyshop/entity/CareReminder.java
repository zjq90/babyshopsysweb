package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("care_reminder")
public class CareReminder extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long memberId;
    private Long babyId;
    private String reminderType;
    private String reminderTitle;
    private String reminderContent;
    private String recommendProducts;
    private Long knowledgeId;
    private LocalDateTime planRemindTime;
    private LocalDateTime actualRemindTime;
    private String operator;
    private String contactResult;
    private String remark;
    private Integer status;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberPhone;
    @TableField(exist = false)
    private String babyName;

    @TableField(exist = false)
    private String title;
    @TableField(exist = false)
    private String content;
    @TableField(exist = false)
    private LocalDate reminderTime;

    public String getTitle() {
        return this.reminderTitle != null ? this.reminderTitle : this.title;
    }

    public void setTitle(String title) {
        this.title = title;
        if (this.reminderTitle == null) {
            this.reminderTitle = title;
        }
    }

    public String getContent() {
        return this.reminderContent != null ? this.reminderContent : this.content;
    }

    public void setContent(String content) {
        this.content = content;
        if (this.reminderContent == null) {
            this.reminderContent = content;
        }
    }

    public LocalDate getReminderTime() {
        if (this.planRemindTime != null) {
            return this.planRemindTime.toLocalDate();
        }
        return this.reminderTime;
    }

    public void setReminderTime(LocalDate reminderTime) {
        this.reminderTime = reminderTime;
        if (this.planRemindTime == null && reminderTime != null) {
            this.planRemindTime = reminderTime.atStartOfDay();
        }
    }
}
