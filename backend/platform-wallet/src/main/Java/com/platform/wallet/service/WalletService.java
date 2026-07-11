package com.platform.wallet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.wallet.dto.BalanceResponse;
import com.platform.wallet.dto.RechargeRequest;
import com.platform.wallet.dto.WithdrawRequest;
import com.platform.wallet.entity.Wallet;

import java.util.Map;

public interface WalletService extends IService<Wallet> {

    /**
     * 创建钱包
     */
    boolean createWallet(Long userId, String currency);

    /**
     * 查询余额
     */
    BalanceResponse getBalance(Long userId, String currency);

    /**
     * 充值
     */
    boolean recharge(RechargeRequest request);

    /**
     * 提现
     */
    boolean withdraw(WithdrawRequest request);

    /**
     * 获取交易记录
     */
    Map<String, Object> getTransactions(Long userId, String type, String status);

    /**
     * 获取钱包信息
     */
    Wallet getWalletByUserId(Long userId, String currency);
}