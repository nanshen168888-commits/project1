package com.platform.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.contract.entity.Contract;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContractMapper extends BaseMapper<Contract> {
}