package com.community.mapper;

import com.community.entity.GroupActivity;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 拼团活动Mapper接口
 */
public interface GroupActivityMapper {
    List<GroupActivity> findList(@Param("status") Integer status);
    GroupActivity findById(@Param("id") Long id);
    /** 查找某商品正在拼团中且未过期的活动 */
    GroupActivity findActiveByGoodsId(@Param("goodsId") Long goodsId);
    /** 查找某商品所有进行中的拼团活动列表 */
    List<GroupActivity> findActiveListByGoodsId(@Param("goodsId") Long goodsId);
    /** 查找已过期但状态仍为拼团中的活动 */
    List<GroupActivity> findExpired();
    int insert(GroupActivity activity);
    int update(GroupActivity activity);
    int countAll();
}
