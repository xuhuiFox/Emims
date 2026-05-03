package com.xuhui.emims.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.system.entity.SysMenu;
import com.xuhui.emims.modules.system.entity.SysUser;
import com.xuhui.emims.modules.system.mapper.SysMenuMapper;
import com.xuhui.emims.modules.system.mapper.SysUserMapper;
import com.xuhui.emims.security.JwtUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SysUserMapper sysUserMapper;
    private final SysMenuMapper sysMenuMapper;
    private final JdbcTemplate jdbcTemplate;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String token = jwtUtils.generateToken(authentication.getName());
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        result.put("username", authentication.getName());

        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));

        Map<String, Object> result = new HashMap<>();
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("avatar", user.getEmail());

        // Get user's role IDs
        List<Long> roleIds = jdbcTemplate.queryForList(
                "SELECT role_id FROM sys_user_role WHERE user_id = ?", Long.class, user.getId());

        // Get menu IDs from roles
        List<Long> menuIds = new ArrayList<>();
        if (!roleIds.isEmpty()) {
            menuIds = jdbcTemplate.queryForList(
                    "SELECT DISTINCT menu_id FROM sys_role_menu WHERE role_id IN (" +
                            roleIds.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")",
                    Long.class);
        }

        // Get menus
        List<SysMenu> menus;
        if (!menuIds.isEmpty()) {
            menus = sysMenuMapper.selectList(
                    new LambdaQueryWrapper<SysMenu>().in(SysMenu::getId, menuIds)
                            .eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSortOrder));
        } else {
            menus = sysMenuMapper.selectList(
                    new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSortOrder));
        }

        result.put("menus", buildMenuTree(menus, 0L));
        result.put("permissions", menus.stream().map(SysMenu::getPerms).filter(Objects::nonNull).collect(Collectors.toList()));

        return Result.success(result);
    }

    private List<MenuNode> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<MenuNode> tree = new ArrayList<>();
        for (SysMenu menu : menus.stream().filter(m -> m.getParentId().equals(parentId))
                .sorted(Comparator.comparingInt(SysMenu::getSortOrder)).toList()) {
            MenuNode node = new MenuNode();
            node.setId(menu.getId());
            node.setParentId(menu.getParentId());
            node.setMenuName(menu.getMenuName());
            node.setMenuType(menu.getMenuType());
            node.setPath(menu.getPath());
            node.setComponent(menu.getComponent());
            node.setPerms(menu.getPerms());
            node.setIcon(menu.getIcon());
            node.setSortOrder(menu.getSortOrder());
            node.setChildren(buildMenuTree(menus, menu.getId()));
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
class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
