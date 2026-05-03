package com.xuhui.emims.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.system.entity.SysRole;
import com.xuhui.emims.modules.system.entity.SysMenu;
import com.xuhui.emims.modules.system.mapper.SysRoleMapper;
import com.xuhui.emims.modules.system.mapper.SysMenuMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.isNotBlank(keyword), SysRole::getRoleName, keyword)
                .orderByDesc(SysRole::getCreateTime);
        Page<SysRole> page = sysRoleMapper.selectPage(
                new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleMapper.selectById(id));
    }

    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        return Result.success(sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 1)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@Valid @RequestBody RoleForm form) {
        SysRole role = new SysRole();
        role.setRoleName(form.getRoleName());
        role.setRoleCode(form.getRoleCode());
        role.setDescription(form.getDescription());
        role.setStatus(1);
        sysRoleMapper.insert(role);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody RoleUpdateForm form) {
        SysRole role = sysRoleMapper.selectById(form.getId());
        if (role == null) {
            return Result.success();
        }
        role.setRoleName(form.getRoleName());
        role.setDescription(form.getDescription());
        sysRoleMapper.updateById(role);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleMapper.deleteById(id);
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE role_id = ?", id);
        return Result.success();
    }

    @GetMapping("/{id}/menus")
    public Result<List<Long>> getRoleMenus(@PathVariable Long id) {
        List<Long> menuIds = jdbcTemplate.queryForList(
                "SELECT menu_id FROM sys_role_menu WHERE role_id = ?", Long.class, id);
        return Result.success(menuIds);
    }

    @PutMapping("/{id}/menus")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> assignMenus(@PathVariable Long id, @RequestBody MenuAssignForm form) {
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", id);
        if (form.getMenuIds() != null && !form.getMenuIds().isEmpty()) {
            for (Long menuId : form.getMenuIds()) {
                jdbcTemplate.update("INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (?, ?)", id, menuId);
            }
        }
        return Result.success();
    }
}

@Data
class RoleForm {
    @NotBlank(message = "角色名称不能为空")
    private String roleName;
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;
    private String description;
}

@Data
class RoleUpdateForm {
    @NotNull(message = "ID不能为空")
    private Long id;
    @NotBlank(message = "角色名称不能为空")
    private String roleName;
    private String description;
}

@Data
class MenuAssignForm {
    private List<Long> menuIds;
}
