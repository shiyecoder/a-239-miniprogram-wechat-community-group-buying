package com.community.controller;

import com.community.common.Result;
import com.community.entity.GoodsCategory;
import com.community.mapper.GoodsCategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 商品分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private GoodsCategoryMapper categoryMapper;

    /** 分页查询分类列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String categoryName) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsCategory> list = categoryMapper.findList(categoryName);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询所有有效分类（下拉框用） */
    @GetMapping("/all")
    public Result<?> all() {
        return Result.success(categoryMapper.findByStatus(1));
    }

    /** 新增分类 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody GoodsCategory category) {
        categoryMapper.insert(category);
        return Result.success("新增成功");
    }

    /** 更新分类 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody GoodsCategory category) {
        categoryMapper.update(category);
        return Result.success("更新成功");
    }

    /** 删除分类 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
