package com.platform.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.wallet.dto.BalanceResponse;
import com.platform.wallet.dto.RechargeRequest;
import com.platform.wallet.dto.WithdrawRequest;
import com.platform.wallet.entity.Transaction;
import com.platform.wallet.entity.Wallet;
import com.platform.wallet.mapper.TransactionMapper;
import com.platform.wallet.mapper.WalletMapper;
import com.platform.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    private final WalletMapper walletMapper;
    private final TransactionMapper transactionMapper;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    @Transactional
    public boolean createWallet(Long userId, String currency) {
        // 检查是否已存在
        LambdaQueryWrapper<Wallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wallet::getUserId, userId)
                .eq(Wallet::getCurrency, currency != null ? currency : "USDT");
        if (walletMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("钱包已存在");
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozenBalance(BigDecimal.ZERO);
        wallet.setCurrency(currency != null ? currency : "USDT");

        return walletMapper.insert(wallet) > 0;
    }

    @Override
    public BalanceResponse getBalance(Long userId, String currency) {
        Wallet wallet = getWalletByUserId(userId, currency != null ? currency : "USDT");
        if (wallet == null) {
            throw new RuntimeException("钱包不存在");
        }
        return new BalanceResponse(
                wallet.getUserId(),
                wallet.getBalance(),
                wallet.getFrozenBalance(),
                wallet.getCurrency()
        );
    }

    @Override
    @Transactional
    public boolean recharge(RechargeRequest request) {
        Wallet wallet = getWalletByUserId(request.getUserId(), request.getCurrency() != null ? request.getCurrency() : "USDT");

        if (wallet == null) {
            // 如果钱包不存在，自动创建
            createWallet(request.getUserId(), request.getCurrency());
            wallet = getWalletByUserId(request.getUserId(), request.getCurrency() != null ? request.getCurrency() : "USDT");
        }

        // 更新余额
        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        walletMapper.updateById(wallet);

        // 创建交易记录
        String txnNo = "DEP" + LocalDateTime.now().format(DATE_FORMAT) + System.currentTimeMillis() % 10000;
        Transaction transaction = new Transaction();
        transaction.setTxnNo(txnNo);
        transaction.setUserId(request.getUserId());
        transaction.setType("DEPOSIT");
        transaction.setAmount(request.getAmount());
        transaction.setFee(BigDecimal.ZERO);
        transaction.setStatus("SUCCESS");
        transaction.setRemark(request.getRemark());
        transactionMapper.insert(transaction);

        return true;
    }

    @Override
    @Transactional
    public boolean withdraw(WithdrawRequest request) {
        Wallet wallet = getWalletByUserId(request.getUserId(), request.getCurrency() != null ? request.getCurrency() : "USDT");

        if (wallet == null) {
            throw new RuntimeException("钱包不存在");
        }

        // 检查余额是否充足
        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("余额不足");
        }

        // 计算手续费（示例：0.1%）
        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.001"));
        BigDecimal actualAmount = request.getAmount().subtract(fee);

        // 更新余额
        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        walletMapper.updateById(wallet);

        // 创建交易记录
        String txnNo = "WIT" + LocalDateTime.now().format(DATE_FORMAT) + System.currentTimeMillis() % 10000;
        Transaction transaction = new Transaction();
        transaction.setTxnNo(txnNo);
        transaction.setUserId(request.getUserId());
        transaction.setType("WITHDRAW");
        transaction.setAmount(actualAmount);
        transaction.setFee(fee);
        transaction.setStatus("SUCCESS");
        transaction.setRemark(request.getRemark() + " 地址:" + request.getAddress());
        transactionMapper.insert(transaction);

        return true;
    }

    @Override
    public Map<String, Object> getTransactions(Long userId, String type, String status) {
        LambdaQueryWrapper<Transaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Transaction::getUserId, userId);

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Transaction::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Transaction::getStatus, status);
        }

        wrapper.orderByDesc(Transaction::getCreateTime);

        List<Transaction> list = transactionMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }

    @Override
    public Wallet getWalletByUserId(Long userId, String currency) {
        LambdaQueryWrapper<Wallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wallet::getUserId, userId)
                .eq(Wallet::getCurrency, currency);
        return walletMapper.selectOne(wrapper);
    }
}