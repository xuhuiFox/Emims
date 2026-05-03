package com.xuhui.emims.modules.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("lab_quality_control")
public class LabQualityControl {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String qcType;
    private String batchNo;
    private Long sampleId;
    private Long itemId;
    private BigDecimal qcValue;
    private BigDecimal standardValue;
    private BigDecimal recoveryRate;
    private Integer isQualified;
    private String analyst;
    private LocalDate testDate;
    @TableField("create_time")
    private LocalDateTime createTime;
}
