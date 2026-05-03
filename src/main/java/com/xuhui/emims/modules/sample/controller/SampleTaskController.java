package com.xuhui.emims.modules.sample.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.common.exception.BusinessException;
import com.xuhui.emims.common.result.ResultCode;
import com.xuhui.emims.modules.sample.entity.SampleTask;
import com.xuhui.emims.modules.sample.entity.SampleTaskPoint;
import com.xuhui.emims.modules.sample.mapper.SampleTaskMapper;
import com.xuhui.emims.modules.sample.mapper.SampleTaskPointMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sample/task")
@RequiredArgsConstructor
public class SampleTaskController {

    private final SampleTaskMapper taskMapper;
    private final SampleTaskPointMapper taskPointMapper;

    @GetMapping("/page")
    public Result<PageResult<SampleTask>> page(PageQuery pageQuery, String keyword, String taskStatus) {
        LambdaQueryWrapper<SampleTask> wrapper = new LambdaQueryWrapper<SampleTask>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(SampleTask::getTaskName, keyword).or().like(SampleTask::getTaskNo, keyword))
                .eq(StringUtils.isNotBlank(taskStatus), SampleTask::getTaskStatus, taskStatus)
                .orderByDesc(SampleTask::getCreateTime);
        Page<SampleTask> page = taskMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping
    public Result<List<SampleTask>> all(Long customerId) {
        return Result.success(taskMapper.selectList(
                new LambdaQueryWrapper<SampleTask>()
                        .eq(customerId != null, SampleTask::getCustomerId, customerId)
                        .orderByDesc(SampleTask::getCreateTime)));
    }

    @GetMapping("/{id}")
    public Result<SampleTask> getById(@PathVariable Long id) {
        return Result.success(taskMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody TaskForm form) {
        SampleTask t = new SampleTask();
        t.setTaskNo(form.getTaskNo());
        t.setTaskName(form.getTaskName());
        t.setCustomerId(form.getCustomerId());
        t.setTaskType(form.getTaskType());
        t.setSamplingDate(form.getSamplingDate());
        t.setSamplers(form.getSamplers());
        t.setTaskStatus("DRAFT");
        t.setRemark(form.getRemark());
        taskMapper.insert(t);
        // Insert associated points
        if (form.getPointIds() != null && !form.getPointIds().isEmpty()) {
            for (int i = 0; i < form.getPointIds().size(); i++) {
                SampleTaskPoint stp = new SampleTaskPoint();
                stp.setTaskId(t.getId());
                stp.setPointId(form.getPointIds().get(i));
                stp.setSortOrder(i);
                taskPointMapper.insert(stp);
            }
        }
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody TaskUpdateForm form) {
        SampleTask t = taskMapper.selectById(form.getId());
        if (t != null) {
            t.setTaskName(form.getTaskName());
            t.setCustomerId(form.getCustomerId());
            t.setTaskType(form.getTaskType());
            t.setSamplingDate(form.getSamplingDate());
            t.setSamplers(form.getSamplers());
            t.setRemark(form.getRemark());
            taskMapper.updateById(t);
            // Replace associated points
            taskPointMapper.delete(new LambdaQueryWrapper<SampleTaskPoint>().eq(SampleTaskPoint::getTaskId, t.getId()));
            if (form.getPointIds() != null && !form.getPointIds().isEmpty()) {
                for (int i = 0; i < form.getPointIds().size(); i++) {
                    SampleTaskPoint stp = new SampleTaskPoint();
                    stp.setTaskId(t.getId());
                    stp.setPointId(form.getPointIds().get(i));
                    stp.setSortOrder(i);
                    taskPointMapper.insert(stp);
                }
            }
        }
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newStatus = body.get("taskStatus");
        if (newStatus == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "taskStatus 不能为空");
        }
        List<String> validStatuses = Arrays.asList("DRAFT", "ASSIGNED", "SAMPLING", "COMPLETED");
        if (!validStatuses.contains(newStatus)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "无效的任务状态: " + newStatus);
        }
        SampleTask t = taskMapper.selectById(id);
        if (t == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "任务不存在");
        }
        t.setTaskStatus(newStatus);
        taskMapper.updateById(t);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        taskPointMapper.delete(new LambdaQueryWrapper<SampleTaskPoint>().eq(SampleTaskPoint::getTaskId, id));
        taskMapper.deleteById(id);
        return Result.success();
    }

    // ---- Task-Point Association ----
    @GetMapping("/{id}/points")
    public Result<List<SampleTaskPoint>> getPoints(@PathVariable Long id) {
        return Result.success(taskPointMapper.selectList(
                new LambdaQueryWrapper<SampleTaskPoint>().eq(SampleTaskPoint::getTaskId, id)));
    }

    @PostMapping("/{id}/points")
    public Result<Void> addPoints(@PathVariable Long id, @RequestBody List<Long> pointIds) {
        for (int i = 0; i < pointIds.size(); i++) {
            SampleTaskPoint stp = new SampleTaskPoint();
            stp.setTaskId(id);
            stp.setPointId(pointIds.get(i));
            stp.setSortOrder(i);
            taskPointMapper.insert(stp);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}/points/{pointId}")
    public Result<Void> removePoint(@PathVariable Long id, @PathVariable Long pointId) {
        taskPointMapper.delete(new LambdaQueryWrapper<SampleTaskPoint>()
                .eq(SampleTaskPoint::getTaskId, id)
                .eq(SampleTaskPoint::getPointId, pointId));
        return Result.success();
    }

    // ---- DTOs ----
    @Data
    static class TaskForm {
        @NotBlank(message = "任务编号不能为空")
        private String taskNo;
        @NotBlank(message = "任务名称不能为空")
        private String taskName;
        private Long customerId;
        private String taskType;
        private LocalDate samplingDate;
        private String samplers;
        private String remark;
        private List<Long> pointIds;
    }

    @Data
    static class TaskUpdateForm {
        private Long id;
        @NotBlank(message = "任务名称不能为空")
        private String taskName;
        private Long customerId;
        private String taskType;
        private LocalDate samplingDate;
        private String samplers;
        private String remark;
        private List<Long> pointIds;
    }
}
