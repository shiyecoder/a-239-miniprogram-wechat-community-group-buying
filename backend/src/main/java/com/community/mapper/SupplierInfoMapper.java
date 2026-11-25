package com.community.mapper;

import com.community.entity.SupplierInfo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 供应商Mapper接口
 */
public interface SupplierInfoMapper {
    List<SupplierInfo> findList(@Param("companyName") String companyName, @Param("auditStatus") Integer auditStatus);
    SupplierInfo findById(@Param("id") Long id);
    SupplierInfo findByUserId(@Param("userId") Long userId);
    int insert(SupplierInfo supplierInfo);
    int update(SupplierInfo supplierInfo);
    int deleteById(@Param("id") Long id);
}
