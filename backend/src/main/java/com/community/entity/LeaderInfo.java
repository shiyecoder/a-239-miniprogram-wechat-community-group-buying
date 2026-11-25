package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 团长信息实体类
 */
@Data
public class LeaderInfo {
    /** ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 真实姓名 */
    private String realName;
    /** 联系电话 */
    private String phone;
    /** 小区名称 */
    private String communityName;
    /** 小区地址 */
    private String communityAddress;
    /** 提货点地址 */
    private String pickupAddress;
    /** 佣金比例 */
    private BigDecimal commissionRate;
    /** 累计收入 */
    private BigDecimal totalIncome;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 审核状态（非数据库字段） */
    private Integer auditStatus;
}
