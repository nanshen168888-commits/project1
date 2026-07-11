package com.platform.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.system.entity.EmailLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmailLogMapper extends BaseMapper<EmailLog> {
}