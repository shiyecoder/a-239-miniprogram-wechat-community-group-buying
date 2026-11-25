package com.community.mapper;

import com.community.entity.LeaderInfo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 团长Mapper接口
 */
public interface LeaderInfoMapper {
    List<LeaderInfo> findList(@Param("realName") String realName, @Param("communityName") String communityName,
                              @Param("auditStatus") Integer auditStatus);
    LeaderInfo findById(@Param("id") Long id);
    LeaderInfo findByUserId(@Param("userId") Long userId);
    int insert(LeaderInfo leaderInfo);
    int update(LeaderInfo leaderInfo);
    int deleteById(@Param("id") Long id);
    /** 团长业绩排行 */
    List<Map<String, Object>> leaderRanking();
}
