package com.xuhui.emims.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.common.result.ResultCode;
import com.xuhui.emims.modules.system.entity.SysUser;
import com.xuhui.emims.modules.system.service.SysUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getRealName, keyword))
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = sysUserService.page(new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@Valid @RequestBody SysUserForm form) {
        SysUser user = new SysUser();
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRealName(form.getRealName());
        user.setPhone(form.getPhone());
        user.setEmail(form.getEmail());
        user.setStatus(form.getStatus());
        sysUserService.save(user);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody SysUserUpdateForm form) {
        SysUser user = sysUserService.getById(form.getId());
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        user.setRealName(form.getRealName());
        user.setPhone(form.getPhone());
        user.setEmail(form.getEmail());
        user.setStatus(form.getStatus());
        sysUserService.updateById(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordForm form) {
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        sysUserService.updateById(user);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody StatusForm form) {
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        user.setStatus(form.getStatus());
        sysUserService.updateById(user);
        return Result.success();
    }
}

@Data
class SysUserForm {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    private String realName;
    private String phone;
    private String email;
    private Integer status = 1;
}

@Data
class SysUserUpdateForm {
    @NotBlank(message = "ID不能为空")
    private Long id;
    private String realName;
    private String phone;
    private String email;
    private Integer status;
}

@Data
class ResetPasswordForm {
    @NotBlank(message = "密码不能为空")
    private String password;
}

@Data
class StatusForm {
    private Integer status;
}
