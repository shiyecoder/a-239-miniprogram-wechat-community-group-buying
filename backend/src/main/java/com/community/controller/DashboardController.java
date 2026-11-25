package com.community.controller;

import com.community.common.Result;
import com.community.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 数据统计控制器 - 为首页图表提供数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private LeaderInfoMapper leaderInfoMapper;

    /**
     * 获取首页概览数据
     */
    @GetMapping("/overview")
    public Result<?> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.countByType(1));      // 用户数
        data.put("leaderCount", userMapper.countByType(2));     // 团长数
        data.put("supplierCount", userMapper.countByType(3));   // 供应商数
        data.put("orderCount", ordersMapper.countAll());        // 总订单数
        data.put("goodsCount", goodsMapper.countAll());         // 在售商品数
        data.put("totalSales", ordersMapper.totalSales());      // 总销售额
        return Result.success(data);
    }

    /**
     * 近7天订单数量趋势图（折线图）
     */
    @GetMapping("/orderTrend")
    public Result<?> orderTrend() {
        return Result.success(ordersMapper.countByDate(7));
    }

    /**
     * 近7天销售额统计（柱状图）
     */
    @GetMapping("/salesTrend")
    public Result<?> salesTrend() {
        return Result.success(ordersMapper.salesByDate(7));
    }

    /**
     * 各分类销售占比（饼图）
     */
    @GetMapping("/categorySales")
    public Result<?> categorySales() {
        return Result.success(goodsMapper.salesByCategory());
    }

    /**
     * 用户增长趋势（折线图）
     */
    @GetMapping("/userGrowth")
    public Result<?> userGrowth() {
        return Result.success(userMapper.countByDate(7));
    }

    /**
     * 团长业绩排行榜（横向柱状图）
     */
    @GetMapping("/leaderRanking")
    public Result<?> leaderRanking() {
        return Result.success(leaderInfoMapper.leaderRanking());
    }

    /**
     * 订单状态分布（环形图）
     */
    @GetMapping("/orderStatus")
    public Result<?> orderStatus() {
        return Result.success(ordersMapper.countByStatus());
    }

    /**
     * 供应商销售排行（管理员首页用）
     */
    @GetMapping("/supplierSales")
    public Result<?> supplierSalesRanking() {
        return Result.success(ordersMapper.supplierRanking());
    }

    /**
     * 指定供应商的销售趋势（供应商端用）
     */
    @GetMapping("/supplierSales/{supplierId}")
    public Result<?> supplierSales(@PathVariable Long supplierId) {
        return Result.success(ordersMapper.salesBySupplier(supplierId));
    }

    /**
     * 供应商商品销量排行
     */
    @GetMapping("/supplierGoodsRank/{supplierId}")
    public Result<?> supplierGoodsRank(@PathVariable Long supplierId) {
        return Result.success(ordersMapper.goodsRankBySupplier(supplierId));
    }

    /**
     * 供应商统计概览
     */
    @GetMapping("/supplierOverview/{supplierId}")
    public Result<?> supplierOverview(@PathVariable Long supplierId) {
        return Result.success(ordersMapper.countBySupplier(supplierId));
    }
}
