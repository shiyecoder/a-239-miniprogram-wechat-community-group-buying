package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 供应商信息实体类
 */
@Data
public class SupplierInfo {
    /** ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 公司名称 */
    private String companyName;
    /** 联系人 */
    private String contactName;
    /** 联系电话 */
    private String contactPhone;
    /** 营业执照图片 */
    private String businessLicense;
    /** 公司地址 */
    private String address;
    /** 公司描述 */
    private String description;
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
