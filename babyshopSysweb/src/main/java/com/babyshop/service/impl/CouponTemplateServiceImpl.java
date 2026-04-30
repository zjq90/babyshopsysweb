package com.babyshop.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CouponTemplate;
import com.babyshop.mapper.CouponTemplateMapper;
import com.babyshop.service.CouponTemplateService;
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
public class CouponTemplateServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplate> implements CouponTemplateService {

    @Override
    public PageResult<CouponTemplate> getPage(Integer pageNum, Integer pageSize, String keyword, Integer couponType, Integer status) {
        Page<CouponTemplate> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(CouponTemplate::getCouponName, keyword)
                    .or().like(CouponTemplate::getTemplateNo, keyword);
        }
        if (couponType != null) {
            wrapper.eq(CouponTemplate::getCouponType, couponType);
        }
        if (status != null) {
            wrapper.eq(CouponTemplate::getStatus, status);
        }
        wrapper.orderByDesc(CouponTemplate::getCreateTime);
        
        Page<CouponTemplate> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public CouponTemplate getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<CouponTemplate> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponTemplate::getStatus, 1)
                .and(w -> w.le(CouponTemplate::getValidStartTime, now)
                        .and(w2 -> w2.ge(CouponTemplate::getValidEndTime, now)
                                .or().isNull(CouponTemplate::getValidEndTime)));
        return this.list(wrapper);
    }

    @Override
    public Result<CouponTemplate> addCoupon(CouponTemplate coupon) {
        if (StrUtil.isBlank(coupon.getCouponName())) {
            return Result.error("优惠券名称不能为空");
        }
        
        if (StrUtil.isBlank(coupon.getTemplateNo())) {
            String templateNo = "CP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) 
                    + IdUtil.getSnowflakeNextIdStr().substring(8, 14);
            coupon.setTemplateNo(templateNo);
        }
        
        if (coupon.getCouponType() == null) {
            coupon.setCouponType(1);
        }
        if (coupon.getDiscountValue() == null) {
            coupon.setDiscountValue(BigDecimal.ZERO);
        }
        if (coupon.getThresholdAmount() == null) {
            coupon.setThresholdAmount(BigDecimal.ZERO);
        }
        if (coupon.getTotalCount() == null) {
            coupon.setTotalCount(100);
        }
        if (coupon.getReceivedCount() == null) {
            coupon.setReceivedCount(0);
        }
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        if (coupon.getPerLimit() == null) {
            coupon.setPerLimit(1);
        }
        
        coupon.setStatus(1);
        this.save(coupon);
        return Result.success("添加成功", coupon);
    }

    @Override
    public Result<CouponTemplate> updateCoupon(CouponTemplate coupon) {
        CouponTemplate exist = this.getById(coupon.getId());
        if (exist == null) {
            return Result.error("优惠券模板不存在");
        }
        this.updateById(coupon);
        return Result.success("更新成功", coupon);
    }

    @Override
    public Result<?> deleteCoupon(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }

    @Override
    public Result<?> updateStatus(Long id, Integer status) {
        CouponTemplate coupon = this.getById(id);
        if (coupon == null) {
            return Result.error("优惠券模板不存在");
        }
        coupon.setStatus(status);
        this.updateById(coupon);
        return Result.success();
    }
}
