package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 佣金记录实体类
 */
@Data
public class CommissionRecord {
    private Long id;
    private Long leaderId;
    private Long orderId;
    private String orderNo;
    private BigDecimal amount;
    /** 状态：0待结算 1已结算 */
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 团长名称（非数据库字段） */
    private String leaderName;
}
