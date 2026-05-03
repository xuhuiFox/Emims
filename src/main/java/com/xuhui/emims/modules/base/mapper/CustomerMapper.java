package com.xuhui.emims.modules.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xuhui.emims.modules.base.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}
