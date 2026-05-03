package com.xuhui.emims.modules.base.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_monitoring_item")
public class MonitoringItem extends BaseEntity {

    private String itemName;
    private String itemCode;
    private String itemType;
    private String unit;
    private String analysisMethod;
    private BigDecimal detectionLimit;
    private Integer status;
}
