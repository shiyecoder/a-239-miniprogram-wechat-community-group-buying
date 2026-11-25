package com.community.mapper;

import com.community.entity.Advertisement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 广告Mapper接口
 */
public interface AdvertisementMapper {
    List<Advertisement> findAll();
    List<Advertisement> findList(@Param("title") String title);
    List<Advertisement> findByStatus(@Param("status") Integer status);
    Advertisement findById(@Param("id") Long id);
    int insert(Advertisement ad);
    int update(Advertisement ad);
    int deleteById(@Param("id") Long id);
}
