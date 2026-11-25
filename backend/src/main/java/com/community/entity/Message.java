package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 消息通知实体类
 */
@Data
public class Message {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    /** 消息类型：1系统通知 2订单通知 3提货提醒 */
    private Integer type;
    /** 是否已读 */
    private Integer isRead;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
