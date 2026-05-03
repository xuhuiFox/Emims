package com.xuhui.emims.modules.base.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_customer")
public class Customer extends BaseEntity {

    private String customerName;
    private String customerCode;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String remark;
}
