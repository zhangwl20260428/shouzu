package com.shouzu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shouzu.common.PageResult;
import com.shouzu.entity.Tenant;

public interface TenantService extends IService<Tenant> {

    PageResult<Tenant> queryPage(Integer pageNum, Integer pageSize, String tenantName, String phone, Integer status);

    boolean checkPhoneUnique(String phone, Long excludeId);
}
