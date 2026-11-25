package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 售后申请实体类
 */
@Data
public class AfterSale {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    /** 类型：1退款 2退货退款 */
    private Integer type;
    private String reason;
    private BigDecimal amount;
    /** 状态：0待处理 1已同意 2已拒绝 */
    private Integer status;
    private String reply;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
}
