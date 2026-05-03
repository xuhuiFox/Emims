package com.xuhui.emims.modules.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xuhui.emims.modules.lab.entity.LabReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface LabReportMapper extends BaseMapper<LabReport> {

    @Select("SELECT COUNT(*) FROM lab_report WHERE report_no LIKE CONCAT('RPT', #{date}, '%')")
    int countByDate(LocalDate date);
}
