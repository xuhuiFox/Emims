package com.xuhui.emims.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_type")
public class SysDictType extends BaseEntity {

    private String dictName;
    private String dictCode;
    private Integer status;
}
