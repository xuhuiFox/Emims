package com.xuhui.emims.modules.sample.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.sample.entity.SampleRecord;
import com.xuhui.emims.modules.sample.mapper.SampleRecordMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/sample/record")
@RequiredArgsConstructor
public class SampleRecordController {

    private final SampleRecordMapper recordMapper;

    @GetMapping("/page")
    public Result<PageResult<SampleRecord>> page(PageQuery pageQuery, String keyword, Long taskId, String sampleStatus) {
        LambdaQueryWrapper<SampleRecord> wrapper = new LambdaQueryWrapper<SampleRecord>()
                .eq(taskId != null, SampleRecord::getTaskId, taskId)
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(SampleRecord::getSampleCode, keyword).or().like(SampleRecord::getSampleName, keyword))
                .eq(StringUtils.isNotBlank(sampleStatus), SampleRecord::getSampleStatus, sampleStatus)
                .orderByDesc(SampleRecord::getCreateTime);
        Page<SampleRecord> page = recordMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<SampleRecord> getById(@PathVariable Long id) {
        return Result.success(recordMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody RecordForm form) {
        SampleRecord r = new SampleRecord();
        r.setSampleCode(generateSampleCode());
        r.setTaskId(form.getTaskId());
        r.setPointId(form.getPointId());
        r.setSampleName(form.getSampleName());
        r.setSampleType(form.getSampleType());
        r.setSamplingDate(form.getSamplingDate());
        r.setWeatherCondition(form.getWeatherCondition());
        r.setContainerType(form.getContainerType());
        r.setPreservative(form.getPreservative());
        r.setSampleStatus("COLLECTED");
        r.setCollector(form.getCollector());
        r.setRemark(form.getRemark());
        recordMapper.insert(r);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody RecordUpdateForm form) {
        SampleRecord r = recordMapper.selectById(form.getId());
        if (r != null) {
            r.setSampleName(form.getSampleName());
            r.setSampleType(form.getSampleType());
            r.setPointId(form.getPointId());
            r.setSamplingDate(form.getSamplingDate());
            r.setWeatherCondition(form.getWeatherCondition());
            r.setContainerType(form.getContainerType());
            r.setPreservative(form.getPreservative());
            r.setCollector(form.getCollector());
            r.setRemark(form.getRemark());
            recordMapper.updateById(r);
        }
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody StatusForm form) {
        SampleRecord r = recordMapper.selectById(id);
        if (r != null) {
            r.setSampleStatus(form.getSampleStatus());
            if ("RECEIVED".equals(form.getSampleStatus())) {
                r.setReceiver(form.getReceiver());
                r.setReceiveDate(LocalDateTime.now());
            }
            recordMapper.updateById(r);
        }
        return Result.success();
    }

    @Data
    static class StatusForm {
        private String sampleStatus;
        private String receiver;
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordMapper.deleteById(id);
        return Result.success();
    }

    private String generateSampleCode() {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int count = recordMapper.countByDate(today);
        return "SMP" + dateStr + String.format("%03d", count + 1);
    }

    @Data
    static class RecordForm {
        private Long taskId;
        private Long pointId;
        @NotBlank(message = "样品名称不能为空")
        private String sampleName;
        private String sampleType;
        private LocalDateTime samplingDate;
        private String weatherCondition;
        private String containerType;
        private String preservative;
        private String collector;
        private String remark;
    }

    @Data
    static class RecordUpdateForm {
        private Long id;
        @NotBlank(message = "样品名称不能为空")
        private String sampleName;
        private String sampleType;
        private Long pointId;
        private LocalDateTime samplingDate;
        private String weatherCondition;
        private String containerType;
        private String preservative;
        private String collector;
        private String remark;
    }
}
