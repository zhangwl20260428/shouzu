package com.shouzu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("house")
public class House extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String communityName;

    private String buildingNumber;

    private String unitNumber;

    private String roomNumber;

    private Integer rentType;

    private BigDecimal price;

    private LocalDate rentDate;

    private Integer chargeType;

    private Integer houseStatus;

    private Integer isPaid;

    private Long tenantId;

    private BigDecimal area;

    private String remark;

    private transient String tenantName;

    private transient String phone;
}
