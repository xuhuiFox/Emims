package com.xuhui.emims.modules.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_record")
public class SampleRecord extends BaseEntity {
    private String sampleCode;
    private Long taskId;
    private Long pointId;
    private String sampleName;
    private String sampleType;
    private LocalDateTime samplingDate;
    private String weatherCondition;
    private String containerType;
    private String preservative;
    private String sampleStatus;
    private String collector;
    private String receiver;
    private LocalDateTime receiveDate;
    private String remark;
}
