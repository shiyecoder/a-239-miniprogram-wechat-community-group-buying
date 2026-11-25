package com.community.mapper;

import com.community.entity.UserCollection;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 收藏Mapper接口
 */
public interface UserCollectionMapper {
    List<UserCollection> findByUserId(@Param("userId") Long userId);
    UserCollection findByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
    int insert(UserCollection collection);
    int deleteById(@Param("id") Long id);
    int deleteByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
}
