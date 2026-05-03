package com.xuhui.emims.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.common.exception.BusinessException;
import com.xuhui.emims.common.result.ResultCode;
import com.xuhui.emims.modules.lab.entity.LabTestResult;
import com.xuhui.emims.modules.lab.mapper.LabTestResultMapper;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/lab/result")
@RequiredArgsConstructor
public class LabTestResultController {

    private final LabTestResultMapper resultMapper;

    @GetMapping("/page")
    public Result<PageResult<LabTestResult>> page(PageQuery pageQuery, String keyword, Long sampleId, String resultStatus) {
        LambdaQueryWrapper<LabTestResult> wrapper = new LambdaQueryWrapper<LabTestResult>()
                .eq(sampleId != null, LabTestResult::getSampleId, sampleId)
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(LabTestResult::getAnalyst, keyword))
                .eq(StringUtils.isNotBlank(resultStatus), LabTestResult::getResultStatus, resultStatus)
                .orderByDesc(LabTestResult::getCreateTime);
        Page<LabTestResult> page = resultMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<LabTestResult> getById(@PathVariable Long id) {
        return Result.success(resultMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody ResultForm form) {
        LabTestResult r = new LabTestResult();
        r.setSampleId(form.getSampleId());
        r.setItemId(form.getItemId());
        r.setTestValue(form.getTestValue());
        r.setUnit(form.getUnit());
        r.setAnalysisMethod(form.getAnalysisMethod());
        r.setAnalyst(form.getAnalyst());
        r.setAnalysisDate(form.getAnalysisDate() != null ? form.getAnalysisDate() : LocalDate.now());
        r.setResultStatus("DRAFT");
        r.setStandardId(form.getStandardId());
        r.setLimitValue(form.getLimitValue());
        r.setRemark(form.getRemark());
        // Auto-determine qualification
        if (form.getTestValue() != null && form.getLimitValue() != null && form.getLimitType() != null) {
            r.setIsQualified(evaluateQualification(form.getTestValue(), form.getLimitValue(), form.getLimitType()) ? 1 : 0);
        }
        resultMapper.insert(r);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ResultUpdateForm form) {
        LabTestResult r = resultMapper.selectById(form.getId());
        if (r != null) {
            r.setTestValue(form.getTestValue());
            r.setUnit(form.getUnit());
            r.setAnalysisMethod(form.getAnalysisMethod());
            r.setAnalyst(form.getAnalyst());
            r.setAnalysisDate(form.getAnalysisDate());
            r.setStandardId(form.getStandardId());
            r.setLimitValue(form.getLimitValue());
            r.setRemark(form.getRemark());
            // Re-evaluate qualification
            if (form.getTestValue() != null && form.getLimitValue() != null && form.getLimitType() != null) {
                r.setIsQualified(evaluateQualification(form.getTestValue(), form.getLimitValue(), form.getLimitType()) ? 1 : 0);
            } else {
                r.setIsQualified(null);
            }
            resultMapper.updateById(r);
        }
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody StatusForm form) {
        LabTestResult r = resultMapper.selectById(id);
        if (r == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "检测结果不存在");
        }
        List<String> validStatuses = Arrays.asList("DRAFT", "SUBMITTED", "REVIEWED", "APPROVED");
        if (!validStatuses.contains(form.getResultStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "无效的状态: " + form.getResultStatus());
        }
        r.setResultStatus(form.getResultStatus());
        if ("REVIEWED".equals(form.getResultStatus()) || "APPROVED".equals(form.getResultStatus())) {
            r.setReviewer(form.getReviewer());
            r.setReviewDate(LocalDate.now());
            r.setReviewOpinion(form.getReviewOpinion());
        }
        resultMapper.updateById(r);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resultMapper.deleteById(id);
        return Result.success();
    }

    private boolean evaluateQualification(BigDecimal testValue, BigDecimal limitValue, String limitType) {
        return switch (limitType) {
            case "上限" -> testValue.compareTo(limitValue) <= 0;
            case "下限" -> testValue.compareTo(limitValue) >= 0;
            default -> testValue.compareTo(limitValue) <= 0;
        };
    }

    @Data
    static class ResultForm {
        private Long sampleId;
        private Long itemId;
        private BigDecimal testValue;
        private String unit;
        private String analysisMethod;
        private String analyst;
        private LocalDate analysisDate;
        private Long standardId;
        private BigDecimal limitValue;
        private String limitType;
        private String remark;
    }

    @Data
    static class ResultUpdateForm {
        private Long id;
        private BigDecimal testValue;
        private String unit;
        private String analysisMethod;
        private String analyst;
        private LocalDate analysisDate;
        private Long standardId;
        private BigDecimal limitValue;
        private String limitType;
        private String remark;
    }

    @Data
    static class StatusForm {
        private String resultStatus;
        private String reviewer;
        private String reviewOpinion;
    }
}
