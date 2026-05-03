package com.xuhui.emims.modules.base.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_monitoring_point")
public class MonitoringPoint extends BaseEntity {

    private String pointName;
    private String pointCode;
    private String pointType;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Long customerId;
    private Integer status;
}
