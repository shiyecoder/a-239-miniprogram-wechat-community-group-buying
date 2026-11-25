package com.community.controller;

import com.community.common.Result;
import com.community.entity.SysMenu;
import com.community.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private SysMenuMapper menuMapper;

    /** 获取菜单树 */
    @GetMapping("/tree")
    public Result<?> tree() {
        List<SysMenu> all = menuMapper.findAll();
        return Result.success(buildTree(all));
    }

    /** 获取菜单列表（平铺） */
    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(menuMapper.findAll());
    }

    /** 新增菜单 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysMenu menu) {
        menuMapper.insert(menu);
        return Result.success("新增成功");
    }

    /** 更新菜单 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysMenu menu) {
        menuMapper.update(menu);
        return Result.success("更新成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        menuMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 构建树形结构 */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        Map<Long, SysMenu> map = new LinkedHashMap<>();
        menus.forEach(m -> { m.setChildren(new ArrayList<>()); map.put(m.getId(), m); });
        List<SysMenu> tree = new ArrayList<>();
        menus.forEach(m -> {
            if (m.getParentId() == 0) tree.add(m);
            else { SysMenu p = map.get(m.getParentId()); if (p != null) p.getChildren().add(m); }
        });
        return tree;
    }
}
