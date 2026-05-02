package com.shouzu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shouzu.common.PageResult;
import com.shouzu.entity.Tenant;
import com.shouzu.mapper.TenantMapper;
import com.shouzu.service.TenantService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements TenantService {

    @Override
    public PageResult<Tenant> queryPage(Integer pageNum, Integer pageSize, String tenantName, 
                                          String phone, Integer status) {
        Page<Tenant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(tenantName)) {
            wrapper.like(Tenant::getTenantName, tenantName);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(Tenant::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(Tenant::getStatus, status);
        }
        wrapper.orderByDesc(Tenant::getCreateTime);
        
        Page<Tenant> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public boolean checkPhoneUnique(String phone, Long excludeId) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tenant::getPhone, phone);
        if (excludeId != null) {
            wrapper.ne(Tenant::getId, excludeId);
        }
        return this.count(wrapper) == 0;
    }
}
