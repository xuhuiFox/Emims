package com.xuhui.emims.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.common.exception.BusinessException;
import com.xuhui.emims.common.result.ResultCode;
import com.xuhui.emims.modules.lab.entity.LabReport;
import com.xuhui.emims.modules.lab.mapper.LabReportMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/lab/report")
@RequiredArgsConstructor
public class LabReportController {

    private final LabReportMapper reportMapper;

    @GetMapping("/page")
    public Result<PageResult<LabReport>> page(PageQuery pageQuery, String keyword, String reportStatus) {
        LambdaQueryWrapper<LabReport> wrapper = new LambdaQueryWrapper<LabReport>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(LabReport::getReportNo, keyword).or().like(LabReport::getReportType, keyword))
                .eq(StringUtils.isNotBlank(reportStatus), LabReport::getReportStatus, reportStatus)
                .orderByDesc(LabReport::getCreateTime);
        Page<LabReport> page = reportMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<LabReport> getById(@PathVariable Long id) {
        return Result.success(reportMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody ReportForm form) {
        LabReport r = new LabReport();
        r.setReportNo(generateReportNo());
        r.setTaskId(form.getTaskId());
        r.setCustomerId(form.getCustomerId());
        r.setReportType(form.getReportType());
        r.setReportStatus("DRAFT");
        r.setCompiler(form.getCompiler());
        r.setCompileDate(LocalDate.now());
        r.setReportContent(form.getReportContent());
        reportMapper.insert(r);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ReportUpdateForm form) {
        LabReport r = reportMapper.selectById(form.getId());
        if (r != null) {
            r.setReportType(form.getReportType());
            r.setCustomerId(form.getCustomerId());
            r.setReportContent(form.getReportContent());
            reportMapper.updateById(r);
        }
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody StatusForm form) {
        LabReport r = reportMapper.selectById(id);
        if (r == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "报告不存在");
        }
        List<String> validStatuses = Arrays.asList("DRAFT", "REVIEWING", "APPROVED", "ISSUED");
        if (!validStatuses.contains(form.getReportStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "无效的报告状态: " + form.getReportStatus());
        }
        r.setReportStatus(form.getReportStatus());
        if ("REVIEWING".equals(form.getReportStatus())) {
            r.setReviewer(form.getReviewer());
            r.setReviewDate(LocalDate.now());
        } else if ("APPROVED".equals(form.getReportStatus())) {
            r.setApprover(form.getApprover());
            r.setApproveDate(LocalDate.now());
        } else if ("ISSUED".equals(form.getReportStatus())) {
            r.setApprover(form.getApprover());
            r.setApproveDate(LocalDate.now());
        }
        reportMapper.updateById(r);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reportMapper.deleteById(id);
        return Result.success();
    }

    private String generateReportNo() {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int count = reportMapper.countByDate(today);
        return "RPT" + dateStr + String.format("%03d", count + 1);
    }

    @Data
    static class ReportForm {
        private Long taskId;
        private Long customerId;
        @NotBlank(message = "报告类型不能为空")
        private String reportType;
        private String compiler;
        private String reportContent;
    }

    @Data
    static class ReportUpdateForm {
        private Long id;
        private String reportType;
        private Long customerId;
        private String reportContent;
    }

    @Data
    static class StatusForm {
        private String reportStatus;
        private String reviewer;
        private String approver;
    }
}
