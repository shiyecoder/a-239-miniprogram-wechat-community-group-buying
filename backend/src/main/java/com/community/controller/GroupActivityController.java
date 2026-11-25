package com.community.controller;

import com.community.common.Result;
import com.community.entity.Goods;
import com.community.entity.GroupActivity;
import com.community.entity.Orders;
import com.community.mapper.GoodsMapper;
import com.community.mapper.GroupActivityMapper;
import com.community.mapper.OrdersMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 拼团活动控制器
 */
@RestController
@RequestMapping("/api/group")
public class GroupActivityController {

    @Autowired
    private GroupActivityMapper groupActivityMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private GoodsMapper goodsMapper;

    /** 分页查询拼团活动（后台管理） */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<GroupActivity> list = groupActivityMapper.findList(status);
        return Result.success(new PageInfo<>(list));
    }

    /** 拼团详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(groupActivityMapper.findById(id));
    }

    /** 查询某商品正在进行的拼团活动（小程序用） */
    @GetMapping("/active/{goodsId}")
    public Result<?> activeList(@PathVariable Long goodsId) {
        List<GroupActivity> list = groupActivityMapper.findActiveListByGoodsId(goodsId);
        return Result.success(list);
    }

    /** 手动结束拼团 */
    @PutMapping("/close/{id}")
    public Result<?> close(@PathVariable Long id) {
        GroupActivity ga = new GroupActivity();
        ga.setId(id);
        ga.setStatus(2);
        groupActivityMapper.update(ga);
        cancelGroupOrders(id);
        return Result.success("已关闭拼团");
    }

    /** 处理过期拼团（可定时调用） */
    @PostMapping("/checkExpired")
    public Result<?> checkExpired() {
        List<GroupActivity> expired = groupActivityMapper.findExpired();
        int count = 0;
        for (GroupActivity ga : expired) {
            ga.setStatus(2);
            groupActivityMapper.update(ga);
            cancelGroupOrders(ga.getId());
            count++;
        }
        return Result.success("处理了 " + count + " 个过期拼团");
    }

    /** 取消某拼团下所有待成团的订单并恢复库存 */
    private void cancelGroupOrders(Long groupId) {
        List<Orders> orders = ordersMapper.findByGroupId(groupId);
        for (Orders order : orders) {
            if (order.getStatus() == 6) {
                Orders update = new Orders();
                update.setId(order.getId());
                update.setStatus(4);
                ordersMapper.update(update);
                if (order.getGoodsId() != null && order.getQuantity() != null) {
                    Goods goods = goodsMapper.findById(order.getGoodsId());
                    if (goods != null) {
                        goods.setStock(goods.getStock() + order.getQuantity());
                        goods.setSales(Math.max(0, goods.getSales() - order.getQuantity()));
                        goodsMapper.update(goods);
                    }
                }
            }
        }
    }
}
