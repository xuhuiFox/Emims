package com.xuhui.emims.modules.sample.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xuhui.emims.modules.sample.entity.SampleRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface SampleRecordMapper extends BaseMapper<SampleRecord> {

    @Select("SELECT COUNT(*) FROM sample_record WHERE sample_code LIKE CONCAT('SMP', #{date}, '%')")
    int countByDate(LocalDate date);
}
