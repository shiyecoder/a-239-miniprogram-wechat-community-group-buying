package com.community.controller;

import com.community.common.Result;
import com.community.entity.*;
import com.community.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private GroupActivityMapper groupActivityMapper;
    @Autowired
    private CommissionRecordMapper commissionMapper;
    @Autowired
    private LeaderInfoMapper leaderInfoMapper;

    /** 分页查询订单列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String orderNo,
                          @RequestParam(required = false) Long userId,
                          @RequestParam(required = false) Long leaderId,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) String goodsName,
                          @RequestParam(required = false) Long supplierId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.findList(orderNo, userId, leaderId, status, goodsName, supplierId);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询订单详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(ordersMapper.findById(id));
    }

    /** 创建订单（支持拼团和普通购买） */
    @PostMapping("/create")
    public Result<?> create(@RequestBody Orders order) {
        Goods goods = goodsMapper.findById(order.getGoodsId());
        if (goods == null || goods.getStatus() != 1) {
            return Result.error("商品不存在或已下架");
        }
        if (goods.getStock() < order.getQuantity()) {
            return Result.error("库存不足");
        }

        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setGoodsName(goods.getGoodsName());
        order.setGoodsImage(goods.getMainImage());
        order.setPickupCode("PKP" + String.format("%06d", new Random().nextInt(999999)));

        boolean isGroupBuy = goods.getGroupNum() != null && goods.getGroupNum() > 0
                && goods.getGroupPrice() != null;

        if (isGroupBuy) {
            order.setPrice(goods.getGroupPrice());
            order.setTotalAmount(order.getPrice().multiply(new BigDecimal(order.getQuantity())));
            order.setStatus(0); // 待付款

            Long joinGroupId = order.getGroupId();
            if (joinGroupId != null) {
                GroupActivity ga = groupActivityMapper.findById(joinGroupId);
                if (ga == null || ga.getStatus() != 0) {
                    return Result.error("该拼团已结束");
                }
                if (new Date().after(ga.getExpireTime())) {
                    ga.setStatus(2);
                    groupActivityMapper.update(ga);
                    return Result.error("该拼团已过期");
                }
                if (ga.getCurrentNum() >= ga.getRequiredNum()) {
                    return Result.error("该拼团已满员");
                }
                int existed = ordersMapper.countByGroupAndUser(joinGroupId, order.getUserId());
                if (existed > 0) {
                    return Result.error("您已参与该拼团，不能重复参加");
                }
                order.setGroupId(joinGroupId);
            }
            // groupId 为 null 时，支付成功后再创建/加入拼团
        } else {
            order.setPrice(goods.getPrice());
            order.setTotalAmount(order.getPrice().multiply(new BigDecimal(order.getQuantity())));
            order.setStatus(0); // 待付款
        }

        ordersMapper.insert(order);

        goods.setStock(goods.getStock() - order.getQuantity());
        goods.setSales(goods.getSales() + order.getQuantity());
        goodsMapper.update(goods);

        return Result.success("下单成功", order);
    }

    /** 支付订单（模拟），拼团商品支付后进入待成团，非拼团直接待发货 */
    @PutMapping("/pay/{id}")
    public Result<?> pay(@PathVariable Long id) {
        Orders existOrder = ordersMapper.findById(id);
        if (existOrder == null) return Result.error("订单不存在");

        Goods goods = goodsMapper.findById(existOrder.getGoodsId());
        boolean isGroupBuy = goods != null && goods.getGroupNum() != null
                && goods.getGroupNum() > 0 && goods.getGroupPrice() != null;

        Orders update = new Orders();
        update.setId(id);
        update.setPayTime(new Date());

        if (isGroupBuy) {
            Long groupId = existOrder.getGroupId();
            GroupActivity targetGroup = null;

            if (groupId != null) {
                targetGroup = groupActivityMapper.findById(groupId);
            } else {
                GroupActivity activeGroup = groupActivityMapper.findActiveByGoodsId(existOrder.getGoodsId());
                boolean canJoin = activeGroup != null
                        && activeGroup.getCurrentNum() < activeGroup.getRequiredNum()
                        && ordersMapper.countByGroupAndUser(activeGroup.getId(), existOrder.getUserId()) == 0;
                if (canJoin) {
                    targetGroup = activeGroup;
                    update.setGroupId(activeGroup.getId());
                } else {
                    GroupActivity newGroup = new GroupActivity();
                    newGroup.setGoodsId(existOrder.getGoodsId());
                    newGroup.setRequiredNum(goods.getGroupNum());
                    newGroup.setCurrentNum(0);
                    newGroup.setStatus(0);
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.HOUR_OF_DAY, goods.getGroupHours() != null ? goods.getGroupHours() : 24);
                    newGroup.setExpireTime(cal.getTime());
                    groupActivityMapper.insert(newGroup);
                    targetGroup = newGroup;
                    update.setGroupId(newGroup.getId());
                }
            }

            if (targetGroup != null && targetGroup.getStatus() == 0) {
                targetGroup.setCurrentNum(targetGroup.getCurrentNum() + 1);
                if (targetGroup.getCurrentNum() >= targetGroup.getRequiredNum()) {
                    targetGroup.setStatus(1); // 已成团
                    groupActivityMapper.update(targetGroup);
                    update.setStatus(1); // 当前订单：待发货
                    // 该拼团下所有"待成团"的订单也改为"待发货"
                    ordersMapper.updateStatusByGroupId(targetGroup.getId(), 1, 6);
                } else {
                    groupActivityMapper.update(targetGroup);
                    update.setStatus(6); // 待成团
                }
            } else {
                update.setStatus(1); // 拼团已结束，直接待发货
            }
        } else {
            update.setStatus(1); // 非拼团：直接待发货
        }

        ordersMapper.update(update);
        return Result.success("支付成功");
    }

    /** 更新订单状态（不允许通过此接口直接完成订单，需通过团长核销） */
    @PutMapping("/updateStatus/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (status == 3) {
            return Result.error("订单完成需由团长核销提货码");
        }
        Orders existOrder = ordersMapper.findById(id);
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(status);
        if (status == 4) order.setCancelTime(new Date());
        ordersMapper.update(order);
        if ((status == 4 || status == 5) && existOrder != null) {
            restoreStock(existOrder);
            // 如果取消的是"待成团"订单，减少拼团人数
            if (existOrder.getStatus() == 6 && existOrder.getGroupId() != null) {
                GroupActivity ga = groupActivityMapper.findById(existOrder.getGroupId());
                if (ga != null && ga.getStatus() == 0) {
                    ga.setCurrentNum(Math.max(0, ga.getCurrentNum() - 1));
                    groupActivityMapper.update(ga);
                }
            }
        }
        return Result.success("操作成功");
    }

    /** 发货 */
    @PutMapping("/ship/{id}")
    public Result<?> ship(@PathVariable Long id) {
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(2); // 待自提
        order.setShipTime(new Date());
        ordersMapper.update(order);
        return Result.success("发货成功");
    }

    /** 核销提货码 */
    @PostMapping("/verify")
    public Result<?> verify(@RequestBody Map<String, String> params) {
        String pickupCode = params.get("pickupCode");
        List<Orders> orders = ordersMapper.findList(null, null, null, 2, null, null);
        Orders target = null;
        for (Orders o : orders) {
            if (pickupCode.equals(o.getPickupCode())) {
                target = o;
                break;
            }
        }
        if (target == null) {
            return Result.error("提货码无效或订单状态不正确");
        }
        Orders update = new Orders();
        update.setId(target.getId());
        update.setStatus(3); // 已完成
        update.setCompleteTime(new Date());
        ordersMapper.update(update);
        generateCommission(target);
        return Result.success("核销成功", target);
    }

    private void generateCommission(Orders order) {
        if (order.getLeaderId() == null || order.getTotalAmount() == null) return;
        LeaderInfo leader = leaderInfoMapper.findByUserId(order.getLeaderId());
        if (leader == null || leader.getCommissionRate() == null) return;
        BigDecimal rate = leader.getCommissionRate().divide(new BigDecimal(100), 4, RoundingMode.HALF_UP);
        BigDecimal amount = order.getTotalAmount().multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return;
        CommissionRecord record = new CommissionRecord();
        record.setLeaderId(order.getLeaderId());
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setAmount(amount);
        record.setStatus(1);
        commissionMapper.insert(record);
        LeaderInfo incomeUpdate = new LeaderInfo();
        incomeUpdate.setId(leader.getId());
        incomeUpdate.setTotalIncome(
            (leader.getTotalIncome() != null ? leader.getTotalIncome() : BigDecimal.ZERO).add(amount)
        );
        leaderInfoMapper.update(incomeUpdate);
    }

    private void restoreStock(Orders order) {
        if (order.getGoodsId() == null || order.getQuantity() == null) return;
        Goods goods = goodsMapper.findById(order.getGoodsId());
        if (goods == null) return;
        goods.setStock(goods.getStock() + order.getQuantity());
        goods.setSales(Math.max(0, goods.getSales() - order.getQuantity()));
        goodsMapper.update(goods);
    }
}
