package com.community.controller;

import com.community.common.Result;
import com.community.entity.Advertisement;
import com.community.mapper.AdvertisementMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 广告管理控制器
 */
@RestController
@RequestMapping("/api/ad")
public class AdvertisementController {

    @Autowired
    private AdvertisementMapper adMapper;

    /** 分页查询广告列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Advertisement> list = adMapper.findList(title);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询启用的广告列表（小程序轮播用） */
    @GetMapping("/active")
    public Result<?> active() {
        return Result.success(adMapper.findByStatus(1));
    }

    /** 新增广告 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Advertisement ad) {
        adMapper.insert(ad);
        return Result.success("新增成功");
    }

    /** 更新广告 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Advertisement ad) {
        adMapper.update(ad);
        return Result.success("更新成功");
    }

    /** 删除广告 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        adMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
