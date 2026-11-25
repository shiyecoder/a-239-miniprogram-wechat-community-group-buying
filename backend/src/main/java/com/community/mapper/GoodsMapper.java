package com.community.mapper;

import com.community.entity.Goods;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 */
public interface GoodsMapper {
    List<Goods> findList(@Param("goodsName") String goodsName, @Param("categoryId") Long categoryId,
                         @Param("supplierId") Long supplierId, @Param("status") Integer status);
    Goods findById(@Param("id") Long id);
    int insert(Goods goods);
    int update(Goods goods);
    int deleteById(@Param("id") Long id);
    /** 按分类统计销售额 */
    List<Map<String, Object>> salesByCategory();
    /** 统计商品总数 */
    int countAll();
}
