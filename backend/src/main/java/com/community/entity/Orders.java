package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体类
 */
@Data
public class Orders {
    /** 订单ID */
    private Long id;
    /** 订单编号 */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 团长ID */
    private Long leaderId;
    /** 商品ID */
    private Long goodsId;
    /** 商品名称 */
    private String goodsName;
    /** 商品图片 */
    private String goodsImage;
    /** 单价 */
    private BigDecimal price;
    /** 数量 */
    private Integer quantity;
    /** 总金额 */
    private BigDecimal totalAmount;
    /** 订单状态 */
    private Integer status;
    /** 提货码 */
    private String pickupCode;
    /** 提货地址 */
    private String pickupAddress;
    /** 收货人姓名 */
    private String receiverName;
    /** 收货人手机号 */
    private String receiverPhone;
    /** 收货人详细地址 */
    private String receiverAddress;
    /** 拼团ID */
    private Long groupId;
    /** 备注 */
    private String remark;
    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date payTime;
    /** 发货时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date shipTime;
    /** 完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date completeTime;
    /** 取消时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date cancelTime;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 用户名（非数据库字段） */
    private String username;
    /** 团长名称（非数据库字段） */
    private String leaderName;
    /** 小区名称（非数据库字段） */
    private String communityName;
}
