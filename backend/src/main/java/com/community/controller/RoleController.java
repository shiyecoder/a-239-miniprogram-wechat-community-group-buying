package com.community.controller;

import com.community.common.Result;
import com.community.entity.SysRole;
import com.community.mapper.SysRoleMapper;
import com.community.mapper.SysMenuMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysMenuMapper menuMapper;

    /** 分页查询角色列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = roleMapper.findList(roleName);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询所有角色（下拉框用） */
    @GetMapping("/all")
    public Result<?> all() {
        return Result.success(roleMapper.findAll());
    }

    /** 新增角色 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysRole role) {
        roleMapper.insert(role);
        return Result.success("新增成功");
    }

    /** 更新角色 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysRole role) {
        roleMapper.update(role);
        return Result.success("更新成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 为角色分配菜单
     * @param params 包含roleId和menuIds
     */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.parseLong(params.get("roleId").toString());
        List<Integer> menuIds = (List<Integer>) params.get("menuIds");
        // 先删除原有的分配关系
        menuMapper.deleteByRoleId(roleId);
        // 重新分配
        if (menuIds != null) {
            for (Integer menuId : menuIds) {
                menuMapper.insertRoleMenu(roleId, menuId.longValue());
            }
        }
        return Result.success("分配成功");
    }

    /** 获取角色已分配的菜单ID列表 */
    @GetMapping("/menuIds/{roleId}")
    public Result<?> getMenuIds(@PathVariable Long roleId) {
        return Result.success(menuMapper.findMenuIdsByRoleId(roleId));
    }
}
