package com.xuhui.emims.modules.lab.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lab_test_result")
public class LabTestResult extends BaseEntity {
    private Long sampleId;
    private Long itemId;
    private BigDecimal testValue;
    private String unit;
    private String analysisMethod;
    private Long instrumentId;
    private String analyst;
    private LocalDate analysisDate;
    private String resultStatus;
    private String reviewer;
    private LocalDate reviewDate;
    private String reviewOpinion;
    private Integer isQualified;
    private Long standardId;
    private BigDecimal limitValue;
    private String remark;
}
