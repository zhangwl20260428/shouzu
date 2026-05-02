package com.shouzu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tenant")
public class Tenant extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantName;

    private Integer gender;

    private Integer age;

    private String phone;

    private String idCard;

    private String address;

    private String remark;

    private Integer status;
}
