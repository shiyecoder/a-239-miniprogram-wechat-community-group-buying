package com.community.controller;

import com.community.common.Result;
import com.community.entity.SysUser;
import com.community.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserMapper userMapper;

    /** 分页查询用户列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) String nickname,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) Integer userType,
                          @RequestParam(required = false) String roleName,
                          @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.findList(username, nickname, phone, userType, roleName, status);
        // 隐藏密码
        list.forEach(u -> u.setPassword(null));
        return Result.success(new PageInfo<>(list));
    }

    /** 查询用户详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null) user.setPassword(null);
        return Result.success(user);
    }

    /** 更新用户信息 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysUser user) {
        // 不允许通过此接口修改密码
        user.setPassword(null);
        userMapper.update(user);
        return Result.success("更新成功");
    }

    /** 修改用户状态（启用/禁用） */
    @PutMapping("/status/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userMapper.update(user);
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }

    /** 审核用户（团长/供应商） */
    @PutMapping("/audit/{id}")
    public Result<?> audit(@PathVariable Long id, @RequestParam Integer auditStatus,
                           @RequestParam(required = false) String reason) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setAuditStatus(auditStatus);
        if (reason != null && !reason.isEmpty()) {
            user.setAuditReason(reason);
        }
        userMapper.update(user);
        return Result.success(auditStatus == 1 ? "审核通过" : "审核拒绝");
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
