package com.platform.wallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.wallet.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {
}