package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.Result;
import com.babyshop.entity.ProductCategory;
import com.babyshop.mapper.ProductCategoryMapper;
import com.babyshop.service.ProductCategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Override
    public List<ProductCategory> getAllCategories() {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getStatus, 1).orderByAsc(ProductCategory::getSort).orderByAsc(ProductCategory::getId);
        return this.list(wrapper);
    }

    @Override
    public List<ProductCategory> getTree() {
        List<ProductCategory> allCategories = getAllCategories();
        Map<Long, List<ProductCategory>> groupByParent = allCategories.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        
        return buildTree(0L, groupByParent);
    }

    private List<ProductCategory> buildTree(Long parentId, Map<Long, List<ProductCategory>> groupByParent) {
        List<ProductCategory> children = groupByParent.getOrDefault(parentId, new ArrayList<>());
        for (ProductCategory category : children) {
            category.setChildren(buildTree(category.getId(), groupByParent));
        }
        return children;
    }

    @Override
    public ProductCategory getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public Result<ProductCategory> addCategory(ProductCategory category) {
        if (StrUtil.isBlank(category.getCategoryName())) {
            return Result.error("分类名称不能为空");
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(1);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        category.setStatus(1);
        
        this.save(category);
        return Result.success("添加成功", category);
    }

    @Override
    public Result<ProductCategory> updateCategory(ProductCategory category) {
        ProductCategory exist = this.getById(category.getId());
        if (exist == null) {
            return Result.error("分类不存在");
        }
        this.updateById(category);
        return Result.success("更新成功", category);
    }

    @Override
    public Result<?> deleteCategory(Long id) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getParentId, id);
        long count = this.count(wrapper);
        if (count > 0) {
            return Result.error("该分类下有子分类，无法删除");
        }
        this.removeById(id);
        return Result.success("删除成功");
    }
}
