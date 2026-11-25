package com.community.mapper;

import com.community.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 */
public interface SysUserMapper {
    /** 根据用户名查询 */
    SysUser findByUsername(@Param("username") String username);
    /** 根据ID查询 */
    SysUser findById(@Param("id") Long id);
    /** 条件查询用户列表 */
    List<SysUser> findList(@Param("username") String username, @Param("nickname") String nickname,
                           @Param("phone") String phone, @Param("userType") Integer userType,
                           @Param("roleName") String roleName, @Param("status") Integer status);
    /** 新增用户 */
    int insert(SysUser user);
    /** 更新用户 */
    int update(SysUser user);
    /** 删除用户 */
    int deleteById(@Param("id") Long id);
    /** 统计用户数量 */
    int countByType(@Param("userType") Integer userType);
    /** 按日期统计新增用户 */
    List<Map<String, Object>> countByDate(@Param("days") int days);
}
