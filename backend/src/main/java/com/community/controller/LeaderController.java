package com.community.controller;

import com.community.common.Result;
import com.community.entity.LeaderInfo;
import com.community.mapper.LeaderInfoMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 团长管理控制器
 */
@RestController
@RequestMapping("/api/leader")
public class LeaderController {

    @Autowired
    private LeaderInfoMapper leaderInfoMapper;

    /** 分页查询团长列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String realName,
                          @RequestParam(required = false) String communityName,
                          @RequestParam(required = false) Integer auditStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<LeaderInfo> list = leaderInfoMapper.findList(realName, communityName, auditStatus);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询团长详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(leaderInfoMapper.findById(id));
    }

    /** 根据用户ID查询团长信息 */
    @GetMapping("/user/{userId}")
    public Result<?> getByUserId(@PathVariable Long userId) {
        return Result.success(leaderInfoMapper.findByUserId(userId));
    }

    /** 添加团长信息 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody LeaderInfo leaderInfo) {
        leaderInfoMapper.insert(leaderInfo);
        return Result.success("添加成功");
    }

    /** 更新团长信息 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody LeaderInfo leaderInfo) {
        leaderInfoMapper.update(leaderInfo);
        return Result.success("更新成功");
    }

    /** 获取所有团长提货点列表（小程序选择用） */
    @GetMapping("/pickupPoints")
    public Result<?> pickupPoints() {
        List<LeaderInfo> list = leaderInfoMapper.findList(null, null, null);
        return Result.success(list);
    }
}
