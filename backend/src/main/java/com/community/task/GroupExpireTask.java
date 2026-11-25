package com.community.task;

import com.community.entity.Goods;
import com.community.entity.GroupActivity;
import com.community.entity.Orders;
import com.community.mapper.GoodsMapper;
import com.community.mapper.GroupActivityMapper;
import com.community.mapper.OrdersMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 拼团自动失效定时任务
 * 每分钟扫描一次已过期但仍为"拼团中"状态的拼团活动，
 * 将其标记为"已失败"，并取消该拼团下所有"待成团"订单、恢复对应库存。
 */
@Component
public class GroupExpireTask {

    private static final Logger log = LoggerFactory.getLogger(GroupExpireTask.class);

    @Autowired
    private GroupActivityMapper groupActivityMapper;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private GoodsMapper goodsMapper;

    /** 每 60 秒执行一次 */
    @Scheduled(fixedDelay = 60_000L, initialDelay = 30_000L)
    public void checkExpiredGroups() {
        List<GroupActivity> expired = groupActivityMapper.findExpired();
        if (expired == null || expired.isEmpty()) return;
        int count = 0;
        for (GroupActivity ga : expired) {
            try {
                ga.setStatus(2); // 已失败
                groupActivityMapper.update(ga);
                cancelGroupOrders(ga.getId());
                count++;
            } catch (Exception e) {
                log.error("处理过期拼团失败 id={}", ga.getId(), e);
            }
        }
        if (count > 0) {
            log.info("[GroupExpireTask] 自动失效 {} 个过期拼团", count);
        }
    }

    /** 取消某拼团下所有待成团的订单并恢复库存 */
    private void cancelGroupOrders(Long groupId) {
        List<Orders> orders = ordersMapper.findByGroupId(groupId);
        for (Orders order : orders) {
            if (order.getStatus() != null && order.getStatus() == 6) {
                Orders update = new Orders();
                update.setId(order.getId());
                update.setStatus(4); // 已取消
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
