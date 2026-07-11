package com.platform.kyc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.kyc.entity.KycAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KycAuditLogMapper extends BaseMapper<KycAuditLog> {
}