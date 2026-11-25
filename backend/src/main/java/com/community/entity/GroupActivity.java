package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 拼团活动实体类
 */
@Data
public class GroupActivity {
    private Long id;
    private Long goodsId;
    private Integer requiredNum;
    private Integer currentNum;
    /** 状态：0拼团中 1已成团 2已失败 */
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 商品名称（非数据库字段） */
    private String goodsName;
}
