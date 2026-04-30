package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.ParentingKnowledge;
import com.babyshop.mapper.ParentingKnowledgeMapper;
import com.babyshop.service.ParentingKnowledgeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParentingKnowledgeServiceImpl extends ServiceImpl<ParentingKnowledgeMapper, ParentingKnowledge> implements ParentingKnowledgeService {

    @Override
    public PageResult<ParentingKnowledge> getPage(Integer pageNum, Integer pageSize, String keyword, String category, Integer status) {
        Page<ParentingKnowledge> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ParentingKnowledge> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ParentingKnowledge::getTitle, keyword)
                    .or().like(ParentingKnowledge::getContent, keyword);
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(ParentingKnowledge::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(ParentingKnowledge::getStatus, status);
        }
        wrapper.orderByDesc(ParentingKnowledge::getCreateTime);
        
        Page<ParentingKnowledge> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public ParentingKnowledge getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<ParentingKnowledge> getByAgeRange(Integer startAge, Integer endAge) {
        LambdaQueryWrapper<ParentingKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentingKnowledge::getStatus, 1)
                .ge(ParentingKnowledge::getSuitableStartAge, startAge)
                .le(ParentingKnowledge::getSuitableEndAge, endAge)
                .orderByDesc(ParentingKnowledge::getViewCount)
                .last("LIMIT 10");
        return this.list(wrapper);
    }

    @Override
    public List<ParentingKnowledge> getHotKnowledge() {
        LambdaQueryWrapper<ParentingKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentingKnowledge::getStatus, 1)
                .orderByDesc(ParentingKnowledge::getViewCount)
                .last("LIMIT 10");
        return this.list(wrapper);
    }

    @Override
    public Result<ParentingKnowledge> addKnowledge(ParentingKnowledge knowledge) {
        if (StrUtil.isBlank(knowledge.getTitle())) {
            return Result.error("标题不能为空");
        }
        if (StrUtil.isBlank(knowledge.getContent())) {
            return Result.error("内容不能为空");
        }
        if (knowledge.getViewCount() == null) {
            knowledge.setViewCount(0);
        }
        if (knowledge.getSort() == null) {
            knowledge.setSort(0);
        }
        if (knowledge.getStatus() == null) {
            knowledge.setStatus(1);
        }
        
        this.save(knowledge);
        return Result.success("添加成功", knowledge);
    }

    @Override
    public Result<ParentingKnowledge> updateKnowledge(ParentingKnowledge knowledge) {
        ParentingKnowledge exist = this.getById(knowledge.getId());
        if (exist == null) {
            return Result.error("育儿知识不存在");
        }
        this.updateById(knowledge);
        return Result.success("更新成功", knowledge);
    }

    @Override
    public Result<?> deleteKnowledge(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }
}
