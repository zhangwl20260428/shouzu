package com.shouzu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shouzu.common.PageResult;
import com.shouzu.common.Result;
import com.shouzu.entity.Tenant;
import com.shouzu.service.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business/tenant")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @GetMapping("/list")
    public Result<PageResult<Tenant>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String tenantName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        PageResult<Tenant> result = tenantService.queryPage(pageNum, pageSize, tenantName, phone, status);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<Tenant>> getAll() {
        List<Tenant> list = tenantService.list(
            new LambdaQueryWrapper<Tenant>().eq(Tenant::getStatus, 1)
                .orderByDesc(Tenant::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Tenant> getById(@PathVariable Long id) {
        Tenant tenant = tenantService.getById(id);
        return Result.success(tenant);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Tenant tenant) {
        if (!tenantService.checkPhoneUnique(tenant.getPhone(), null)) {
            return Result.error("手机号已存在");
        }
        if (tenant.getStatus() == null) {
            tenant.setStatus(1);
        }
        boolean success = tenantService.save(tenant);
        return success ? Result.success(success) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Tenant tenant) {
        if (!tenantService.checkPhoneUnique(tenant.getPhone(), tenant.getId())) {
            return Result.error("手机号已存在");
        }
        boolean success = tenantService.updateById(tenant);
        return success ? Result.success(success) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = tenantService.removeById(id);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = tenantService.removeByIds(ids);
        return success ? Result.success(success) : Result.error("删除失败");
    }
}
