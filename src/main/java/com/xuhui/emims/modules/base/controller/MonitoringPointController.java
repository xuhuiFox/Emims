package com.xuhui.emims.modules.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.base.entity.MonitoringPoint;
import com.xuhui.emims.modules.base.mapper.MonitoringPointMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/base/point")
@RequiredArgsConstructor
public class MonitoringPointController {

    private final MonitoringPointMapper pointMapper;

    @GetMapping("/page")
    public Result<PageResult<MonitoringPoint>> page(PageQuery pageQuery, String keyword, Long customerId) {
        LambdaQueryWrapper<MonitoringPoint> wrapper = new LambdaQueryWrapper<MonitoringPoint>()
                .eq(customerId != null, MonitoringPoint::getCustomerId, customerId)
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(MonitoringPoint::getPointName, keyword).or().like(MonitoringPoint::getPointCode, keyword))
                .orderByDesc(MonitoringPoint::getCreateTime);
        Page<MonitoringPoint> page = pointMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/all")
    public Result<List<MonitoringPoint>> all(Long customerId) {
        return Result.success(pointMapper.selectList(
                new LambdaQueryWrapper<MonitoringPoint>()
                        .eq(customerId != null, MonitoringPoint::getCustomerId, customerId)));
    }

    @GetMapping("/{id}")
    public Result<MonitoringPoint> getById(@PathVariable Long id) {
        return Result.success(pointMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody PointForm form) {
        MonitoringPoint p = new MonitoringPoint();
        p.setPointName(form.getPointName());
        p.setPointCode(form.getPointCode());
        p.setPointType(form.getPointType());
        p.setAddress(form.getAddress());
        p.setLongitude(form.getLongitude());
        p.setLatitude(form.getLatitude());
        p.setCustomerId(form.getCustomerId());
        p.setStatus(1);
        pointMapper.insert(p);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody PointUpdateForm form) {
        MonitoringPoint p = pointMapper.selectById(form.getId());
        if (p != null) {
            p.setPointName(form.getPointName());
            p.setPointType(form.getPointType());
            p.setAddress(form.getAddress());
            p.setLongitude(form.getLongitude());
            p.setLatitude(form.getLatitude());
            p.setCustomerId(form.getCustomerId());
            pointMapper.updateById(p);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pointMapper.deleteById(id);
        return Result.success();
    }
}

@Data
class PointForm {
    @NotBlank(message = "点位名称不能为空")
    private String pointName;
    @NotBlank(message = "点位编码不能为空")
    private String pointCode;
    private String pointType;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Long customerId;
}

@Data
class PointUpdateForm {
    private Long id;
    @NotBlank(message = "点位名称不能为空")
    private String pointName;
    private String pointType;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Long customerId;
}
