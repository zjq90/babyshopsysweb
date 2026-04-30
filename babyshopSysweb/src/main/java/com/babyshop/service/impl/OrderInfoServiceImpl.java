package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.OrderInfo;
import com.babyshop.mapper.OrderInfoMapper;
import com.babyshop.service.OrderInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {

    @Override
    public PageResult<OrderInfo> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer status) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(OrderInfo::getMemberId, memberId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(OrderInfo::getOrderNo, keyword);
        }
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        
        Page<OrderInfo> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public OrderInfo getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public OrderInfo getByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getOrderNo, orderNo);
        return this.getOne(wrapper);
    }

    @Override
    public List<OrderInfo> getByMemberId(Long memberId) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getMemberId, memberId).orderByDesc(OrderInfo::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public Result<OrderInfo> addOrder(OrderInfo order) {
        if (StrUtil.isBlank(order.getOrderNo())) {
            return Result.error("订单号不能为空");
        }
        if (order.getStatus() == null) {
            order.setStatus(1);
        }
        this.save(order);
        return Result.success("添加成功", order);
    }

    @Override
    public Result<OrderInfo> updateOrder(OrderInfo order) {
        OrderInfo exist = this.getById(order.getId());
        if (exist == null) {
            return Result.error("订单不存在");
        }
        this.updateById(order);
        return Result.success("更新成功", order);
    }

    @Override
    public Result<?> updateStatus(Long id, Integer status) {
        OrderInfo order = this.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        order.setStatus(status);
        this.updateById(order);
        return Result.success();
    }
}
