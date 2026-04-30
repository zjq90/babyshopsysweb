package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.OrderInfo;

import java.util.List;

public interface OrderInfoService {
    
    PageResult<OrderInfo> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer status);
    
    OrderInfo getDetail(Long id);
    
    OrderInfo getByOrderNo(String orderNo);
    
    List<OrderInfo> getByMemberId(Long memberId);
    
    Result<OrderInfo> addOrder(OrderInfo order);
    
    Result<OrderInfo> updateOrder(OrderInfo order);
    
    Result<?> updateStatus(Long id, Integer status);
}
