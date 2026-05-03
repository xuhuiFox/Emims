package com.xuhui.emims.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.system.entity.SysMenu;
import com.xuhui.emims.modules.system.mapper.SysMenuMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuMapper sysMenuMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/tree")
    public Result<List<MenuNode>> tree() {
        List<SysMenu> menus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSortOrder));

        List<MenuNode> nodes = menus.stream().map(m -> {
            MenuNode node = new MenuNode();
            node.setId(m.getId());
            node.setParentId(m.getParentId());
            node.setMenuName(m.getMenuName());
            node.setMenuType(m.getMenuType());
            node.setPath(m.getPath());
            node.setComponent(m.getComponent());
            node.setPerms(m.getPerms());
            node.setIcon(m.getIcon());
            node.setSortOrder(m.getSortOrder());
            return node;
        }).collect(Collectors.toList());

        List<MenuNode> tree = buildTree(nodes, 0L);
        return Result.success(tree);
    }

    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(sysMenuMapper.selectById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@Valid @RequestBody MenuForm form) {
        SysMenu menu = new SysMenu();
        menu.setParentId(form.getParentId() != null ? form.getParentId() : 0L);
        menu.setMenuName(form.getMenuName());
        menu.setMenuType(form.getMenuType());
        menu.setPath(form.getPath());
        menu.setComponent(form.getComponent());
        menu.setPerms(form.getPerms());
        menu.setIcon(form.getIcon());
        menu.setSortOrder(form.getSortOrder() != null ? form.getSortOrder() : 0);
        menu.setStatus(1);
        sysMenuMapper.insert(menu);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody MenuUpdateForm form) {
        SysMenu menu = sysMenuMapper.selectById(form.getId());
        if (menu == null) {
            return Result.success();
        }
        menu.setParentId(form.getParentId() != null ? form.getParentId() : 0L);
        menu.setMenuName(form.getMenuName());
        menu.setMenuType(form.getMenuType());
        menu.setPath(form.getPath());
        menu.setComponent(form.getComponent());
        menu.setPerms(form.getPerms());
        menu.setIcon(form.getIcon());
        menu.setSortOrder(form.getSortOrder() != null ? form.getSortOrder() : 0);
        sysMenuMapper.updateById(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        // Check children
        Long count = sysMenuMapper.selectCount(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id));
        if (count > 0) {
            return Result.error(400, "请先删除子菜单");
        }
        sysMenuMapper.deleteById(id);
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE menu_id = ?", id);
        return Result.success();
    }

    private List<MenuNode> buildTree(List<MenuNode> nodes, Long parentId) {
        List<MenuNode> tree = new ArrayList<>();
        for (MenuNode node : nodes.stream().filter(n -> n.getParentId().equals(parentId))
                .sorted(Comparator.comparingInt(MenuNode::getSortOrder)).toList()) {
            node.setChildren(buildTree(nodes, node.getId()));
            tree.add(node);
        }
        return tree;
    }

    @Data
    public static class MenuNode {
        private Long id;
        private Long parentId;
        private String menuName;
        private String menuType;
        private String path;
        private String component;
        private String perms;
        private String icon;
        private Integer sortOrder;
        private List<MenuNode> children;
    }
}

@Data
class MenuForm {
    private Long parentId;
    @NotBlank(message = "菜单名称不能为空")
    private String menuName;
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sortOrder;
}

@Data
class MenuUpdateForm {
    @NotNull(message = "ID不能为空")
    private Long id;
    private Long parentId;
    @NotBlank(message = "菜单名称不能为空")
    private String menuName;
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sortOrder;
}
