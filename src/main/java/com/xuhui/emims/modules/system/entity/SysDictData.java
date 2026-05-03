package com.xuhui.emims.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity {

    private String dictCode;
    private String dictLabel;
    private String dictValue;
    private Integer sortOrder;
    private Integer status;
}
