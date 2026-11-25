package com.community.mapper;

import com.community.entity.CommissionRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 佣金记录Mapper接口
 */
public interface CommissionRecordMapper {
    List<CommissionRecord> findByLeaderId(@Param("leaderId") Long leaderId);
    List<CommissionRecord> findAll();
    int insert(CommissionRecord record);
    int update(CommissionRecord record);
}
