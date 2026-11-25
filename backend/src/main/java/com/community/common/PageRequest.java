package com.community.common;

import lombok.Data;

/**
 * 分页请求参数基类
 */
@Data
public class PageRequest {
    /** 当前页码，默认第1页 */
    private Integer pageNum = 1;
    /** 每页条数，默认10条 */
    private Integer pageSize = 10;
}
