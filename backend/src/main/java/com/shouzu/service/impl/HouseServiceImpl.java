package com.shouzu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shouzu.common.PageResult;
import com.shouzu.entity.House;
import com.shouzu.entity.Tenant;
import com.shouzu.mapper.HouseMapper;
import com.shouzu.service.HouseService;
import com.shouzu.service.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HouseServiceImpl extends ServiceImpl<HouseMapper, House> implements HouseService {

    @Autowired
    private TenantService tenantService;

    @Override
    public PageResult<House> queryPage(Integer pageNum, Integer pageSize, String communityName, 
                                         String roomNumber, Integer rentType, Integer houseStatus, 
                                         Integer isPaid) {
        Page<House> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(communityName)) {
            wrapper.like(House::getCommunityName, communityName);
        }
        if (StringUtils.hasText(roomNumber)) {
            wrapper.like(House::getRoomNumber, roomNumber);
        }
        if (rentType != null) {
            wrapper.eq(House::getRentType, rentType);
        }
        if (houseStatus != null) {
            wrapper.eq(House::getHouseStatus, houseStatus);
        }
        if (isPaid != null) {
            wrapper.eq(House::getIsPaid, isPaid);
        }
        wrapper.orderByDesc(House::getCreateTime);
        
        Page<House> result = this.page(page, wrapper);
        
        List<House> records = result.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            List<Long> tenantIds = records.stream()
                .filter(house -> house.getTenantId() != null)
                .map(House::getTenantId)
                .distinct()
                .collect(Collectors.toList());
            
            if (!CollectionUtils.isEmpty(tenantIds)) {
                List<Tenant> tenants = tenantService.listByIds(tenantIds);
                Map<Long, Tenant> tenantMap = tenants.stream()
                    .collect(Collectors.toMap(Tenant::getId, tenant -> tenant));
                
                for (House house : records) {
                    if (house.getTenantId() != null && tenantMap.containsKey(house.getTenantId())) {
                        Tenant tenant = tenantMap.get(house.getTenantId());
                        house.setTenantName(tenant.getTenantName());
                        house.setPhone(tenant.getPhone());
                    }
                }
            }
        }
        
        return new PageResult<>(result.getTotal(), records);
    }

    @Override
    public boolean assignTenant(Long houseId, Long tenantId) {
        House house = this.getById(houseId);
        if (house == null) {
            return false;
        }
        if (tenantId != null) {
            house.setTenantId(tenantId);
            house.setHouseStatus(1);
        } else {
            house.setTenantId(null);
            house.setHouseStatus(0);
        }
        return this.updateById(house);
    }

    @Override
    public boolean updatePaymentStatus(Long houseId, Integer isPaid) {
        House house = this.getById(houseId);
        if (house == null) {
            return false;
        }
        house.setIsPaid(isPaid);
        return this.updateById(house);
    }

    @Override
    public long getUnpaidCount() {
        return this.count(new LambdaQueryWrapper<House>()
                .eq(House::getHouseStatus, 1)
                .eq(House::getIsPaid, 0));
    }

    @Override
    public long getUnrentedCount() {
        return this.count(new LambdaQueryWrapper<House>()
                .eq(House::getHouseStatus, 0));
    }
}
