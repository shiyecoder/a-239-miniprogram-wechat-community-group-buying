package com.community.mapper;

import com.community.entity.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告Mapper接口
 */
public interface NoticeMapper {
    List<Notice> findAll();
    List<Notice> findList(@Param("title") String title);
    List<Notice> findByStatus(@Param("status") Integer status);
    Notice findById(@Param("id") Long id);
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(@Param("id") Long id);
}
