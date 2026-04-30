package com.babyshop.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Product;
import com.babyshop.entity.ProductCategory;
import com.babyshop.mapper.ProductCategoryMapper;
import com.babyshop.mapper.ProductMapper;
import com.babyshop.service.ProductService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductCategoryMapper categoryMapper;

    @Override
    public PageResult<Product> getPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Product::getProductName, keyword)
                    .or().like(Product::getBarCode, keyword)
                    .or().like(Product::getProductNo, keyword));
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        
        Page<Product> result = this.page(page, wrapper);
        
        for (Product product : result.getRecords()) {
            if (product.getCategoryId() != null) {
                ProductCategory category = categoryMapper.selectById(product.getCategoryId());
                if (category != null) {
                    product.setCategoryName(category.getCategoryName());
                }
            }
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public Product getDetail(Long id) {
        Product product = this.getById(id);
        if (product != null && product.getCategoryId() != null) {
            ProductCategory category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                product.setCategoryName(category.getCategoryName());
            }
        }
        return product;
    }

    @Override
    public List<Product> getByCategoryId(Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId).eq(Product::getStatus, 1)
                .orderByDesc(Product::getSort).orderByDesc(Product::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public List<Product> getHotProducts() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getIsHot, 1).eq(Product::getStatus, 1)
                .orderByDesc(Product::getSort).last("LIMIT 10");
        return this.list(wrapper);
    }

    @Override
    public List<Product> getNewProducts() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getIsNew, 1).eq(Product::getStatus, 1)
                .orderByDesc(Product::getSort).last("LIMIT 10");
        return this.list(wrapper);
    }

    @Override
    public Result<Product> addProduct(Product product) {
        if (StrUtil.isBlank(product.getProductNo())) {
            String productNo = "P" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) 
                    + IdUtil.getSnowflakeNextIdStr().substring(8, 14);
            product.setProductNo(productNo);
        }
        
        if (product.getCostPrice() == null) {
            product.setCostPrice(BigDecimal.ZERO);
        }
        if (product.getSalePrice() == null) {
            product.setSalePrice(BigDecimal.ZERO);
        }
        if (product.getVipPrice() == null) {
            product.setVipPrice(product.getSalePrice());
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (product.getSort() == null) {
            product.setSort(0);
        }
        product.setStatus(1);
        
        this.save(product);
        return Result.success("添加成功", product);
    }

    @Override
    public Result<Product> updateProduct(Product product) {
        Product exist = this.getById(product.getId());
        if (exist == null) {
            return Result.error("商品不存在");
        }
        this.updateById(product);
        return Result.success("更新成功", product);
    }

    @Override
    public Result<?> deleteProduct(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }

    @Override
    public Result<?> updateStock(Long id, Integer stock) {
        Product product = this.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        product.setStock(stock);
        this.updateById(product);
        return Result.success();
    }
}
