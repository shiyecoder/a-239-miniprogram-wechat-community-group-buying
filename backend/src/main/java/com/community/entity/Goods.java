package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 */
@Data
public class Goods {
    /** 商品ID */
    private Long id;
    /** 商品名称 */
    private String goodsName;
    /** 分类ID */
    private Long categoryId;
    /** 供应商ID */
    private Long supplierId;
    /** 价格 */
    private BigDecimal price;
    /** 拼团价格 */
    private BigDecimal groupPrice;
    /** 库存 */
    private Integer stock;
    /** 销量 */
    private Integer sales;
    /** 主图 */
    private String mainImage;
    /** 商品图片（多张逗号分隔） */
    private String images;
    /** 描述 */
    private String description;
    /** 单位 */
    private String unit;
    /** 拼团人数 */
    private Integer groupNum;
    /** 拼团有效期（小时） */
    private Integer groupHours;
    /** 状态：0待审核 1已上架 2已下架 3审核拒绝 */
    private Integer status;
    /** 审核拒绝原因 */
    private String auditReason;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 分类名称（非数据库字段） */
    private String categoryName;
    /** 供应商名称（非数据库字段） */
    private String supplierName;
}
