package com.xuhui.emims.modules.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.base.entity.Standard;
import com.xuhui.emims.modules.base.entity.StandardItem;
import com.xuhui.emims.modules.base.mapper.StandardItemMapper;
import com.xuhui.emims.modules.base.mapper.StandardMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/base/standard")
@RequiredArgsConstructor
public class StandardController {

    private final StandardMapper standardMapper;
    private final StandardItemMapper standardItemMapper;

    @GetMapping("/page")
    public Result<PageResult<Standard>> page(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<Standard> wrapper = new LambdaQueryWrapper<Standard>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(Standard::getStandardName, keyword).or().like(Standard::getStandardCode, keyword))
                .orderByDesc(Standard::getCreateTime);
        Page<Standard> page = standardMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/all")
    public Result<List<Standard>> all() {
        return Result.success(standardMapper.selectList(
                new LambdaQueryWrapper<Standard>().orderByDesc(Standard::getCreateTime)));
    }

    @GetMapping("/{id}")
    public Result<Standard> getById(@PathVariable Long id) {
        return Result.success(standardMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody StandardForm form) {
        Standard s = new Standard();
        s.setStandardName(form.getStandardName());
        s.setStandardCode(form.getStandardCode());
        s.setStandardType(form.getStandardType());
        s.setPublishDate(form.getPublishDate());
        s.setStatus(1);
        standardMapper.insert(s);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody StandardUpdateForm form) {
        Standard s = standardMapper.selectById(form.getId());
        if (s != null) {
            s.setStandardName(form.getStandardName());
            s.setStandardType(form.getStandardType());
            s.setPublishDate(form.getPublishDate());
            standardMapper.updateById(s);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        standardItemMapper.delete(new LambdaQueryWrapper<StandardItem>().eq(StandardItem::getStandardId, id));
        standardMapper.deleteById(id);
        return Result.success();
    }

    // ---- Standard Items ----
    @GetMapping("/{id}/items")
    public Result<List<StandardItem>> getItems(@PathVariable Long id) {
        return Result.success(standardItemMapper.selectList(
                new LambdaQueryWrapper<StandardItem>().eq(StandardItem::getStandardId, id)));
    }

    @PostMapping("/item")
    public Result<Void> addItem(@Valid @RequestBody StandardItemForm form) {
        StandardItem si = new StandardItem();
        si.setStandardId(form.getStandardId());
        si.setItemId(form.getItemId());
        si.setLimitValue(form.getLimitValue());
        si.setLimitType(form.getLimitType());
        si.setRemark(form.getRemark());
        standardItemMapper.insert(si);
        return Result.success();
    }

    @PutMapping("/item")
    public Result<Void> updateItem(@Valid @RequestBody StandardItemUpdateForm form) {
        StandardItem si = standardItemMapper.selectById(form.getId());
        if (si != null) {
            si.setLimitValue(form.getLimitValue());
            si.setLimitType(form.getLimitType());
            si.setRemark(form.getRemark());
            standardItemMapper.updateById(si);
        }
        return Result.success();
    }

    @DeleteMapping("/item/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        standardItemMapper.deleteById(id);
        return Result.success();
    }
}

@Data
class StandardForm {
    @NotBlank(message = "标准名称不能为空")
    private String standardName;
    @NotBlank(message = "标准编号不能为空")
    private String standardCode;
    private String standardType;
    private LocalDate publishDate;
}

@Data
class StandardUpdateForm {
    private Long id;
    @NotBlank(message = "标准名称不能为空")
    private String standardName;
    private String standardType;
    private LocalDate publishDate;
}

@Data
class StandardItemForm {
    private Long standardId;
    private Long itemId;
    private BigDecimal limitValue;
    private String limitType;
    private String remark;
}

@Data
class StandardItemUpdateForm {
    private Long id;
    private BigDecimal limitValue;
    private String limitType;
    private String remark;
}
