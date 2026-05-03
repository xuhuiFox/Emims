package com.xuhui.emims.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.system.entity.SysDictData;
import com.xuhui.emims.modules.system.entity.SysDictType;
import com.xuhui.emims.modules.system.service.SysDictDataService;
import com.xuhui.emims.modules.system.service.SysDictTypeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/dict")
@RequiredArgsConstructor
public class DictController {

    private final SysDictTypeService dictTypeService;
    private final SysDictDataService dictDataService;

    // ---- Dict Type ----
    @GetMapping("/type/page")
    public Result<PageResult<SysDictType>> typePage(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<SysDictType>()
                .like(StringUtils.isNotBlank(keyword), SysDictType::getDictName, keyword)
                .or().like(StringUtils.isNotBlank(keyword), SysDictType::getDictCode, keyword)
                .orderByDesc(SysDictType::getCreateTime);
        Page<SysDictType> page = dictTypeService.page(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/type/{id}")
    public Result<SysDictType> typeGetById(@PathVariable Long id) {
        return Result.success(dictTypeService.getById(id));
    }

    @PostMapping("/type")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> typeCreate(@Valid @RequestBody DictTypeForm form) {
        SysDictType type = new SysDictType();
        type.setDictName(form.getDictName());
        type.setDictCode(form.getDictCode());
        type.setStatus(1);
        dictTypeService.save(type);
        return Result.success();
    }

    @PutMapping("/type")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> typeUpdate(@Valid @RequestBody DictTypeUpdateForm form) {
        SysDictType type = dictTypeService.getById(form.getId());
        if (type != null) {
            type.setDictName(form.getDictName());
            type.setDictCode(form.getDictCode());
            dictTypeService.updateById(type);
        }
        return Result.success();
    }

    @DeleteMapping("/type/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> typeDelete(@PathVariable Long id) {
        SysDictType type = dictTypeService.getById(id);
        if (type != null) {
            dictDataService.remove(new LambdaQueryWrapper<SysDictData>().eq(SysDictData::getDictCode, type.getDictCode()));
        }
        dictTypeService.removeById(id);
        return Result.success();
    }

    // ---- Dict Data ----
    @GetMapping("/data/{dictCode}")
    public Result<List<SysDictData>> dataList(@PathVariable String dictCode) {
        List<SysDictData> list = dictDataService.list(
                new LambdaQueryWrapper<SysDictData>()
                        .eq(SysDictData::getDictCode, dictCode)
                        .eq(SysDictData::getStatus, 1)
                        .orderByAsc(SysDictData::getSortOrder));
        return Result.success(list);
    }

    @GetMapping("/data/page")
    public Result<PageResult<SysDictData>> dataPage(PageQuery pageQuery, String dictCode) {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<SysDictData>()
                .eq(StringUtils.isNotBlank(dictCode), SysDictData::getDictCode, dictCode)
                .orderByAsc(SysDictData::getSortOrder);
        Page<SysDictData> page = dictDataService.page(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @PostMapping("/data")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> dataCreate(@Valid @RequestBody DictDataForm form) {
        SysDictData data = new SysDictData();
        data.setDictCode(form.getDictCode());
        data.setDictLabel(form.getDictLabel());
        data.setDictValue(form.getDictValue());
        data.setSortOrder(form.getSortOrder() != null ? form.getSortOrder() : 0);
        data.setStatus(1);
        dictDataService.save(data);
        return Result.success();
    }

    @PutMapping("/data")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> dataUpdate(@Valid @RequestBody DictDataUpdateForm form) {
        SysDictData data = dictDataService.getById(form.getId());
        if (data != null) {
            data.setDictLabel(form.getDictLabel());
            data.setDictValue(form.getDictValue());
            data.setSortOrder(form.getSortOrder() != null ? form.getSortOrder() : 0);
            dictDataService.updateById(data);
        }
        return Result.success();
    }

    @DeleteMapping("/data/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> dataDelete(@PathVariable Long id) {
        dictDataService.removeById(id);
        return Result.success();
    }
}

@Data
class DictTypeForm {
    @NotBlank(message = "字典名称不能为空")
    private String dictName;
    @NotBlank(message = "字典编码不能为空")
    private String dictCode;
}

@Data
class DictTypeUpdateForm {
    private Long id;
    @NotBlank(message = "字典名称不能为空")
    private String dictName;
    @NotBlank(message = "字典编码不能为空")
    private String dictCode;
}

@Data
class DictDataForm {
    @NotBlank(message = "字典编码不能为空")
    private String dictCode;
    @NotBlank(message = "字典标签不能为空")
    private String dictLabel;
    @NotBlank(message = "字典值不能为空")
    private String dictValue;
    private Integer sortOrder;
}

@Data
class DictDataUpdateForm {
    private Long id;
    @NotBlank(message = "字典标签不能为空")
    private String dictLabel;
    @NotBlank(message = "字典值不能为空")
    private String dictValue;
    private Integer sortOrder;
}
