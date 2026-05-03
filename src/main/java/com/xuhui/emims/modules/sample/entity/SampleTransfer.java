package com.xuhui.emims.modules.sample.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sample_transfer")
public class SampleTransfer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sampleId;
    private String fromUser;
    private String toUser;
    private LocalDateTime transferTime;
    private String transferStatus;
    private LocalDateTime confirmTime;
    private String remark;
    @TableField("create_time")
    private LocalDateTime createTime;
}
