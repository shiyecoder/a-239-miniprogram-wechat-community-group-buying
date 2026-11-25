package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 用户收藏实体类
 */
@Data
public class UserCollection {
    private Long id;
    private Long userId;
    private Long goodsId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 商品名称（非数据库字段） */
    private String goodsName;
    /** 商品图片（非数据库字段） */
    private String goodsImage;
    /** 商品价格（非数据库字段） */
    private java.math.BigDecimal goodsPrice;
}
