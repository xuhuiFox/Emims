package com.xuhui.emims.modules.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.base.entity.MonitoringItem;
import com.xuhui.emims.modules.base.mapper.MonitoringItemMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/base/item")
@RequiredArgsConstructor
public class MonitoringItemController {

    private final MonitoringItemMapper itemMapper;

    @GetMapping("/page")
    public Result<PageResult<MonitoringItem>> page(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<MonitoringItem> wrapper = new LambdaQueryWrapper<MonitoringItem>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(MonitoringItem::getItemName, keyword).or().like(MonitoringItem::getItemCode, keyword))
                .orderByDesc(MonitoringItem::getCreateTime);
        Page<MonitoringItem> page = itemMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/all")
    public Result<List<MonitoringItem>> all() {
        return Result.success(itemMapper.selectList(
                new LambdaQueryWrapper<MonitoringItem>().orderByAsc(MonitoringItem::getItemName)));
    }

    @GetMapping("/{id}")
    public Result<MonitoringItem> getById(@PathVariable Long id) {
        return Result.success(itemMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody ItemForm form) {
        MonitoringItem item = new MonitoringItem();
        item.setItemName(form.getItemName());
        item.setItemCode(form.getItemCode());
        item.setItemType(form.getItemType());
        item.setUnit(form.getUnit());
        item.setAnalysisMethod(form.getAnalysisMethod());
        item.setDetectionLimit(form.getDetectionLimit());
        item.setStatus(1);
        itemMapper.insert(item);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ItemUpdateForm form) {
        MonitoringItem item = itemMapper.selectById(form.getId());
        if (item != null) {
            item.setItemName(form.getItemName());
            item.setItemType(form.getItemType());
            item.setUnit(form.getUnit());
            item.setAnalysisMethod(form.getAnalysisMethod());
            item.setDetectionLimit(form.getDetectionLimit());
            itemMapper.updateById(item);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        itemMapper.deleteById(id);
        return Result.success();
    }
}

@Data
class ItemForm {
    @NotBlank(message = "项目名称不能为空")
    private String itemName;
    @NotBlank(message = "项目编码不能为空")
    private String itemCode;
    private String itemType;
    private String unit;
    private String analysisMethod;
    private BigDecimal detectionLimit;
}

@Data
class ItemUpdateForm {
    private Long id;
    @NotBlank(message = "项目名称不能为空")
    private String itemName;
    private String itemType;
    private String unit;
    private String analysisMethod;
    private BigDecimal detectionLimit;
}
