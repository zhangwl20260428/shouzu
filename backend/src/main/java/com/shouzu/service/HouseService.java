package com.shouzu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shouzu.common.PageResult;
import com.shouzu.entity.House;

public interface HouseService extends IService<House> {

    PageResult<House> queryPage(Integer pageNum, Integer pageSize, String communityName, String roomNumber, 
                                  Integer rentType, Integer houseStatus, Integer isPaid);

    boolean assignTenant(Long houseId, Long tenantId);

    boolean updatePaymentStatus(Long houseId, Integer isPaid);

    long getUnpaidCount();

    long getUnrentedCount();
}
