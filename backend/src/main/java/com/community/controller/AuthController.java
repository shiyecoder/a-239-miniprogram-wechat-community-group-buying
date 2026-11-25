package com.community.controller;

import com.community.common.Result;
import com.community.entity.SysUser;
import com.community.mapper.SysUserMapper;
import com.community.mapper.SysMenuMapper;
import com.community.entity.SysMenu;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;
import java.security.MessageDigest;

/**
 * 登录认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysMenuMapper menuMapper;

    /**
     * 登录接口
     * @param params 包含username和password
     * @return 用户信息
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 校验密码（MD5加密比对）
        String md5Password = md5(password);
        if (!md5Password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        if (user.getAuditStatus() == 0) {
            return Result.error("账号正在审核中，请耐心等待");
        }
        if (user.getAuditStatus() == 2) {
            return Result.error("账号审核未通过");
        }
        // 不返回密码
        user.setPassword(null);
        // 获取用户菜单
        List<SysMenu> menus = new ArrayList<>();
        if (user.getRoleId() != null) {
            menus = menuMapper.findByRoleId(user.getRoleId());
            menus = buildMenuTree(menus);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("menus", menus);
        return Result.success("登录成功", result);
    }

    /**
     * 注册接口（供应商/团长/用户注册）
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        // 检查用户名是否存在
        SysUser exists = userMapper.findByUsername(user.getUsername());
        if (exists != null) {
            return Result.error("用户名已存在");
        }
        // 密码MD5加密
        user.setPassword(md5(user.getPassword()));
        // 设置默认值
        if (user.getUserType() == null) {
            user.setUserType(1); // 默认普通用户
        }
        user.setStatus(1);
        // 供应商和团长需要审核
        if (user.getUserType() == 2 || user.getUserType() == 3) {
            user.setAuditStatus(0);
        } else {
            user.setAuditStatus(1);
        }
        // 根据用户类型设置默认角色
        if (user.getUserType() == 1) user.setRoleId(4L);
        else if (user.getUserType() == 2) user.setRoleId(3L);
        else if (user.getUserType() == 3) user.setRoleId(2L);
        userMapper.insert(user);
        return Result.success("注册成功");
    }

    /**
     * 修改密码
     */
    @PostMapping("/updatePassword")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        Long userId = Long.parseLong(params.get("userId"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        SysUser user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!md5(oldPassword).equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(md5(newPassword));
        userMapper.update(update);
        return Result.success("密码修改成功");
    }

    /**
     * 构建菜单树形结构
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        Map<Long, SysMenu> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getId(), menu);
        }
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() == 0) {
                tree.add(menu);
            } else {
                SysMenu parent = menuMap.get(menu.getParentId());
                if (parent != null) {
                    parent.getChildren().add(menu);
                }
            }
        }
        return tree;
    }

    /**
     * MD5加密工具方法
     */
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
}
