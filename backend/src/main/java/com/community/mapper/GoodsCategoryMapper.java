package com.community.mapper;

import com.community.entity.GoodsCategory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品分类Mapper接口
 */
public interface GoodsCategoryMapper {
    List<GoodsCategory> findAll();
    List<GoodsCategory> findList(@Param("categoryName") String categoryName);
    List<GoodsCategory> findByStatus(@Param("status") Integer status);
    GoodsCategory findById(@Param("id") Long id);
    int insert(GoodsCategory category);
    int update(GoodsCategory category);
    int deleteById(@Param("id") Long id);
}
