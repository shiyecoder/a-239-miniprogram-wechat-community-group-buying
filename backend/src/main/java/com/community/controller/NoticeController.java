package com.community.controller;

import com.community.common.Result;
import com.community.entity.Notice;
import com.community.mapper.NoticeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeMapper noticeMapper;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(noticeMapper.findList(title)));
    }

    @GetMapping("/active")
    public Result<?> active() { return Result.success(noticeMapper.findByStatus(1)); }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) { return Result.success(noticeMapper.findById(id)); }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Notice notice) { noticeMapper.insert(notice); return Result.success("新增成功"); }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Notice notice) { noticeMapper.update(notice); return Result.success("更新成功"); }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) { noticeMapper.deleteById(id); return Result.success("删除成功"); }
}
