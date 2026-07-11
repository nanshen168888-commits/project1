package com.platform.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.auth.entity.AuthInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthInfoMapper extends BaseMapper<AuthInfo> {
}