package com.community.mapper;

import com.community.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 */
public interface SysMenuMapper {
    List<SysMenu> findAll();
    SysMenu findById(@Param("id") Long id);
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);
    int insert(SysMenu menu);
    int update(SysMenu menu);
    int deleteById(@Param("id") Long id);
    /** 删除角色的所有菜单分配 */
    int deleteByRoleId(@Param("roleId") Long roleId);
    /** 为角色分配菜单 */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
    /** 查询角色拥有的菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
}
