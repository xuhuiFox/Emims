package com.xuhui.emims.modules.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_task")
public class SampleTask extends BaseEntity {
    private String taskNo;
    private String taskName;
    private Long customerId;
    private String taskType;
    private LocalDate samplingDate;
    private String samplers;
    private String taskStatus;
    private String remark;
    private Long createBy;
}
