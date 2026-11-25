package com.community.controller;

import com.community.common.Result;
import com.community.entity.SupplierInfo;
import com.community.mapper.SupplierInfoMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 供应商管理控制器
 */
@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierInfoMapper supplierInfoMapper;

    /** 分页查询供应商列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String companyName,
                          @RequestParam(required = false) Integer auditStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<SupplierInfo> list = supplierInfoMapper.findList(companyName, auditStatus);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询供应商详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(supplierInfoMapper.findById(id));
    }

    /** 根据用户ID查询供应商信息 */
    @GetMapping("/user/{userId}")
    public Result<?> getByUserId(@PathVariable Long userId) {
        return Result.success(supplierInfoMapper.findByUserId(userId));
    }

    /** 添加供应商信息 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SupplierInfo supplierInfo) {
        supplierInfoMapper.insert(supplierInfo);
        return Result.success("添加成功");
    }

    /** 更新供应商信息 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SupplierInfo supplierInfo) {
        supplierInfoMapper.update(supplierInfo);
        return Result.success("更新成功");
    }
}
