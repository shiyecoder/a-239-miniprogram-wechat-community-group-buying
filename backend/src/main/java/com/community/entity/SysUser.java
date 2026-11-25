package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class SysUser {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 头像路径 */
    private String avatar;
    /** 性别：0未知 1男 2女 */
    private Integer gender;
    /** 角色ID */
    private Long roleId;
    /** 用户类型：1普通用户 2团长 3供应商 4管理员 */
    private Integer userType;
    /** 状态：0禁用 1正常 */
    private Integer status;
    /** 审核状态：0待审核 1已通过 2已拒绝 */
    private Integer auditStatus;
    /** 审核拒绝原因 */
    private String auditReason;
    /** 地址 */
    private String address;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 角色名称（非数据库字段） */
    private String roleName;
}
