package com.community.controller;

import com.community.common.Result;
import com.community.entity.*;
import com.community.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 售后/收藏/佣金/消息 综合控制器
 */
@RestController
@RequestMapping("/api")
public class CommonController {

    @Autowired
    private AfterSaleMapper afterSaleMapper;
    @Autowired
    private UserCollectionMapper collectionMapper;
    @Autowired
    private CommissionRecordMapper commissionMapper;
    @Autowired
    private MessageMapper messageMapper;

    // ========== 售后管理 ==========
    @GetMapping("/aftersale/list")
    public Result<?> afterSaleList(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String orderNo,
                                    @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(afterSaleMapper.findList(orderNo, status)));
    }

    @GetMapping("/aftersale/user/{userId}")
    public Result<?> afterSaleByUser(@PathVariable Long userId) {
        return Result.success(afterSaleMapper.findByUserId(userId));
    }

    @PostMapping("/aftersale/add")
    public Result<?> addAfterSale(@RequestBody AfterSale afterSale) {
        afterSale.setStatus(0);
        afterSaleMapper.insert(afterSale);
        return Result.success("售后申请已提交");
    }

    @PutMapping("/aftersale/handle")
    public Result<?> handleAfterSale(@RequestBody AfterSale afterSale) {
        afterSaleMapper.update(afterSale);
        return Result.success("处理完成");
    }

    // ========== 收藏管理 ==========
    @GetMapping("/collection/list/{userId}")
    public Result<?> collectionList(@PathVariable Long userId,
                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(collectionMapper.findByUserId(userId)));
    }

    @PostMapping("/collection/toggle")
    public Result<?> toggleCollection(@RequestBody UserCollection collection) {
        UserCollection exists = collectionMapper.findByUserAndGoods(collection.getUserId(), collection.getGoodsId());
        if (exists != null) {
            collectionMapper.deleteByUserAndGoods(collection.getUserId(), collection.getGoodsId());
            return Result.success("已取消收藏");
        } else {
            collectionMapper.insert(collection);
            return Result.success("收藏成功");
        }
    }

    @GetMapping("/collection/check")
    public Result<?> checkCollection(@RequestParam Long userId, @RequestParam Long goodsId) {
        return Result.success(collectionMapper.findByUserAndGoods(userId, goodsId) != null);
    }

    // ========== 佣金管理 ==========
    @GetMapping("/commission/list/{leaderId}")
    public Result<?> commissionList(@PathVariable Long leaderId,
                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(commissionMapper.findByLeaderId(leaderId)));
    }

    // ========== 消息管理 ==========
    @GetMapping("/message/list/{userId}")
    public Result<?> messageList(@PathVariable Long userId,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(messageMapper.findByUserId(userId)));
    }

    @PutMapping("/message/read/{id}")
    public Result<?> readMessage(@PathVariable Long id) {
        messageMapper.markRead(id);
        return Result.success();
    }

    @PutMapping("/message/readAll/{userId}")
    public Result<?> readAllMessages(@PathVariable Long userId) {
        messageMapper.markAllRead(userId);
        return Result.success();
    }

    @GetMapping("/message/unread/{userId}")
    public Result<?> unreadCount(@PathVariable Long userId) {
        return Result.success(messageMapper.countUnread(userId));
    }
}
