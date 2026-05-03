package com.xuhui.emims.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.lab.entity.LabQualityControl;
import com.xuhui.emims.modules.lab.mapper.LabQualityControlMapper;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/lab/qc")
@RequiredArgsConstructor
public class LabQualityControlController {

    private final LabQualityControlMapper qcMapper;

    @GetMapping("/page")
    public Result<PageResult<LabQualityControl>> page(PageQuery pageQuery, String qcType, Long sampleId) {
        LambdaQueryWrapper<LabQualityControl> wrapper = new LambdaQueryWrapper<LabQualityControl>()
                .eq(StringUtils.isNotBlank(qcType), LabQualityControl::getQcType, qcType)
                .eq(sampleId != null, LabQualityControl::getSampleId, sampleId)
                .orderByDesc(LabQualityControl::getCreateTime);
        Page<LabQualityControl> page = qcMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody QcForm form) {
        LabQualityControl qc = new LabQualityControl();
        qc.setQcType(form.getQcType());
        qc.setBatchNo(form.getBatchNo());
        qc.setSampleId(form.getSampleId());
        qc.setItemId(form.getItemId());
        qc.setQcValue(form.getQcValue());
        qc.setStandardValue(form.getStandardValue());
        qc.setRecoveryRate(form.getRecoveryRate());
        qc.setIsQualified(form.getIsQualified());
        qc.setAnalyst(form.getAnalyst());
        qc.setTestDate(form.getTestDate() != null ? form.getTestDate() : LocalDate.now());
        qc.setCreateTime(LocalDateTime.now());
        qcMapper.insert(qc);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody QcUpdateForm form) {
        LabQualityControl qc = qcMapper.selectById(form.getId());
        if (qc != null) {
            qc.setQcType(form.getQcType());
            qc.setBatchNo(form.getBatchNo());
            qc.setSampleId(form.getSampleId());
            qc.setItemId(form.getItemId());
            qc.setQcValue(form.getQcValue());
            qc.setStandardValue(form.getStandardValue());
            qc.setRecoveryRate(form.getRecoveryRate());
            qc.setIsQualified(form.getIsQualified());
            qc.setAnalyst(form.getAnalyst());
            qc.setTestDate(form.getTestDate());
            qcMapper.updateById(qc);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        qcMapper.deleteById(id);
        return Result.success();
    }

    @Data
    static class QcForm {
        private String qcType;
        private String batchNo;
        private Long sampleId;
        private Long itemId;
        private BigDecimal qcValue;
        private BigDecimal standardValue;
        private BigDecimal recoveryRate;
        private Integer isQualified;
        private String analyst;
        private LocalDate testDate;
    }

    @Data
    static class QcUpdateForm {
        private Long id;
        private String qcType;
        private String batchNo;
        private Long sampleId;
        private Long itemId;
        private BigDecimal qcValue;
        private BigDecimal standardValue;
        private BigDecimal recoveryRate;
        private Integer isQualified;
        private String analyst;
        private LocalDate testDate;
    }
}
