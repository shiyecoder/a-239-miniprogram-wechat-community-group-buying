package com.community.mapper;

import com.community.entity.Orders;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
public interface OrdersMapper {
    List<Orders> findList(@Param("orderNo") String orderNo, @Param("userId") Long userId,
                          @Param("leaderId") Long leaderId, @Param("status") Integer status,
                          @Param("goodsName") String goodsName, @Param("supplierId") Long supplierId);
    Orders findById(@Param("id") Long id);
    Orders findByOrderNo(@Param("orderNo") String orderNo);
    int insert(Orders order);
    int update(Orders order);
    /** 按日期统计订单数 */
    List<Map<String, Object>> countByDate(@Param("days") int days);
    /** 按日期统计销售额 */
    List<Map<String, Object>> salesByDate(@Param("days") int days);
    /** 按状态统计订单数 */
    List<Map<String, Object>> countByStatus();
    /** 统计总订单数 */
    int countAll();
    /** 统计总销售额 */
    Map<String, Object> totalSales();
    /** 按供应商统计 */
    List<Map<String, Object>> salesBySupplier(@Param("supplierId") Long supplierId);
    /** 供应商销售排行 */
    List<Map<String, Object>> supplierRanking();
    /** 供应商商品销量排行 */
    List<Map<String, Object>> goodsRankBySupplier(@Param("supplierId") Long supplierId);
    /** 供应商统计概览 */
    Map<String, Object> countBySupplier(@Param("supplierId") Long supplierId);
    /** 查询用户在某拼团中是否已有订单 */
    int countByGroupAndUser(@Param("groupId") Long groupId, @Param("userId") Long userId);
    /** 批量更新某拼团下的订单状态 */
    int updateStatusByGroupId(@Param("groupId") Long groupId, @Param("status") Integer status, @Param("oldStatus") Integer oldStatus);
    /** 查询某拼团下的所有有效订单 */
    List<Orders> findByGroupId(@Param("groupId") Long groupId);
}
