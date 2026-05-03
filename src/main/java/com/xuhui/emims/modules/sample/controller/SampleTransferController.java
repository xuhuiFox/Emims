package com.xuhui.emims.modules.sample.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuhui.emims.common.exception.BusinessException;
import com.xuhui.emims.common.result.ResultCode;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.sample.entity.SampleTransfer;
import com.xuhui.emims.modules.sample.mapper.SampleTransferMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sample/transfer")
@RequiredArgsConstructor
public class SampleTransferController {

    private final SampleTransferMapper transferMapper;

    @GetMapping("/list")
    public Result<List<SampleTransfer>> list(Long sampleId) {
        return Result.success(transferMapper.selectList(
                new LambdaQueryWrapper<SampleTransfer>()
                        .eq(sampleId != null, SampleTransfer::getSampleId, sampleId)
                        .orderByAsc(SampleTransfer::getCreateTime)));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody TransferForm form) {
        SampleTransfer t = new SampleTransfer();
        t.setSampleId(form.getSampleId());
        t.setFromUser(form.getFromUser());
        t.setToUser(form.getToUser());
        t.setTransferTime(LocalDateTime.now());
        t.setTransferStatus("PENDING");
        t.setRemark(form.getRemark());
        t.setCreateTime(LocalDateTime.now());
        transferMapper.insert(t);
        return Result.success();
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        SampleTransfer t = transferMapper.selectById(id);
        if (t == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "流转记录不存在");
        }
        t.setTransferStatus("CONFIRMED");
        t.setConfirmTime(LocalDateTime.now());
        transferMapper.updateById(t);
        return Result.success();
    }

    @Data
    static class TransferForm {
        private Long sampleId;
        @NotBlank(message = "移交人不能为空")
        private String fromUser;
        @NotBlank(message = "接收人不能为空")
        private String toUser;
        private String remark;
    }
}
