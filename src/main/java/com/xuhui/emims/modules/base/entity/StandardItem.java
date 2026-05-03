package com.xuhui.emims.modules.base.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_standard_item")
public class StandardItem extends com.xuhui.emims.common.entity.BaseEntity {

    private Long standardId;
    private Long itemId;
    private BigDecimal limitValue;
    private String limitType;
    private String remark;
}
