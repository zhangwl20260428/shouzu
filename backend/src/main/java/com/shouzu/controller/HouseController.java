package com.shouzu.controller;

import com.shouzu.common.PageResult;
import com.shouzu.common.Result;
import com.shouzu.entity.House;
import com.shouzu.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/business/house")
public class HouseController {

    @Autowired
    private HouseService houseService;

    @GetMapping("/list")
    public Result<PageResult<House>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String communityName,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) Integer rentType,
            @RequestParam(required = false) Integer houseStatus,
            @RequestParam(required = false) Integer isPaid) {
        PageResult<House> result = houseService.queryPage(pageNum, pageSize, communityName, 
                roomNumber, rentType, houseStatus, isPaid);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<House> getById(@PathVariable Long id) {
        House house = houseService.getById(id);
        return Result.success(house);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("unpaidCount", houseService.getUnpaidCount());
        result.put("unrentedCount", houseService.getUnrentedCount());
        result.put("totalCount", houseService.count());
        return Result.success(result);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody House house) {
        if (house.getHouseStatus() == null) {
            house.setHouseStatus(0);
        }
        if (house.getIsPaid() == null) {
            house.setIsPaid(0);
        }
        boolean success = houseService.save(house);
        return success ? Result.success(success) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody House house) {
        boolean success = houseService.updateById(house);
        return success ? Result.success(success) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = houseService.removeById(id);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = houseService.removeByIds(ids);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @PostMapping("/assign-tenant")
    public Result<Boolean> assignTenant(@RequestBody Map<String, Object> params) {
        try {
            Long houseId = Long.valueOf(params.get("houseId").toString());
            Long tenantId = params.get("tenantId") != null ? 
                Long.valueOf(params.get("tenantId").toString()) : null;
            boolean success = houseService.assignTenant(houseId, tenantId);
            return success ? Result.success(success) : Result.error("分配租客失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/payment-status/{houseId}")
    public Result<Boolean> updatePaymentStatus(@PathVariable Long houseId, @RequestBody Map<String, Object> params) {
        Integer isPaid = Integer.valueOf(params.get("isPaid").toString());
        boolean success = houseService.updatePaymentStatus(houseId, isPaid);
        return success ? Result.success(success) : Result.error("更新缴费状态失败");
    }
}
