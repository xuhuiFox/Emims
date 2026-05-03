package com.xuhui.emims.modules.base.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xuhui.emims.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_standard")
public class Standard extends BaseEntity {

    private String standardName;
    private String standardCode;
    private String standardType;
    private LocalDate publishDate;
    private Integer status;
}
