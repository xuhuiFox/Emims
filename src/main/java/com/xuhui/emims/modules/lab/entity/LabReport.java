package com.xuhui.emims.modules.lab.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lab_report")
public class LabReport extends BaseEntity {
    private String reportNo;
    private Long taskId;
    private Long customerId;
    private String reportType;
    private String reportStatus;
    private String compiler;
    private LocalDate compileDate;
    private String reviewer;
    private LocalDate reviewDate;
    private String approver;
    private LocalDate approveDate;
    private String reportContent;
}
