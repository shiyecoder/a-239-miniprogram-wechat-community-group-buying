package com.community.mapper;

import com.community.entity.Message;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 消息Mapper接口
 */
public interface MessageMapper {
    List<Message> findByUserId(@Param("userId") Long userId);
    int insert(Message message);
    int markRead(@Param("id") Long id);
    int markAllRead(@Param("userId") Long userId);
    int countUnread(@Param("userId") Long userId);
}
