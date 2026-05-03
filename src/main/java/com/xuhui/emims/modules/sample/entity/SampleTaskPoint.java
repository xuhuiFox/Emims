package com.xuhui.emims.modules.sample.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sample_task_point")
public class SampleTaskPoint {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long pointId;
    private Integer sortOrder;
}
