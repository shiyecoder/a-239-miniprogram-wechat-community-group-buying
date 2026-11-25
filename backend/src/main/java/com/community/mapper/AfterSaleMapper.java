package com.community.mapper;

import com.community.entity.AfterSale;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 售后Mapper接口
 */
public interface AfterSaleMapper {
    List<AfterSale> findList(@Param("orderNo") String orderNo, @Param("status") Integer status);
    List<AfterSale> findByUserId(@Param("userId") Long userId);
    AfterSale findById(@Param("id") Long id);
    int insert(AfterSale afterSale);
    int update(AfterSale afterSale);
}
