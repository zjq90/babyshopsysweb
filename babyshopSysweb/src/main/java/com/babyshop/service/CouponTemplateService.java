package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CouponTemplate;

import java.util.List;

public interface CouponTemplateService {
    
    PageResult<CouponTemplate> getPage(Integer pageNum, Integer pageSize, String keyword, Integer couponType, Integer status);
    
    CouponTemplate getDetail(Long id);
    
    List<CouponTemplate> getAvailableCoupons();
    
    Result<CouponTemplate> addCoupon(CouponTemplate coupon);
    
    Result<CouponTemplate> updateCoupon(CouponTemplate coupon);
    
    Result<?> deleteCoupon(List<Long> ids);
    
    Result<?> updateStatus(Long id, Integer status);
}
