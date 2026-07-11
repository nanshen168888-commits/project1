package com.platform.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.contract.dto.OrderRequest;
import com.platform.contract.entity.ContractOrder;
import com.platform.contract.mapper.ContractOrderMapper;
import com.platform.contract.service.ContractOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractOrderServiceImpl extends ServiceImpl<ContractOrderMapper, ContractOrder> implements ContractOrderService {

    private final ContractOrderMapper contractOrderMapper;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    @Override
    @Transactional
    public ContractOrder openOrder(OrderRequest request) {
        // 生成订单编号
        String orderNo = "ORD" + LocalDateTime.now().format(DATE_FORMAT);

        ContractOrder order = new ContractOrder();
        order.setOrderNo(orderNo);
        order.setUserId(request.getUserId());
        order.setSymbol(request.getSymbol());
        order.setSide(request.getSide());
        order.setQuantity(request.getQuantity());
        order.setEntryPrice(request.getEntryPrice());
        order.setCurrentPrice(request.getEntryPrice());
        order.setLeverage(request.getLeverage());
        order.setMargin(request.getMargin());
        order.setPnl(BigDecimal.ZERO);
        order.setStatus("OPEN");

        contractOrderMapper.insert(order);
        return order;
    }

    @Override
    @Transactional
    public ContractOrder closeOrder(Long orderId) {
        ContractOrder order = contractOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"OPEN".equals(order.getStatus())) {
            throw new RuntimeException("订单已平仓");
        }

        BigDecimal currentPrice = order.getCurrentPrice();
        BigDecimal entryPrice = order.getEntryPrice();
        BigDecimal quantity = order.getQuantity();

        BigDecimal pnl;
        if ("long".equals(order.getSide())) {
            pnl = currentPrice.subtract(entryPrice).multiply(quantity);
        } else {
            pnl = entryPrice.subtract(currentPrice).multiply(quantity);
        }

        order.setExitPrice(currentPrice);
        order.setPnl(pnl);
        order.setStatus("CLOSED");
        order.setExitTime(LocalDateTime.now());

        contractOrderMapper.updateById(order);
        return order;
    }

    @Override
    public List<ContractOrder> getOpenOrders(Long userId) {
        LambdaQueryWrapper<ContractOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractOrder::getUserId, userId)
                .eq(ContractOrder::getStatus, "OPEN")
                .orderByDesc(ContractOrder::getCreateTime);
        return contractOrderMapper.selectList(wrapper);
    }

    @Override
    public List<ContractOrder> getClosedOrders(Long userId) {
        LambdaQueryWrapper<ContractOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractOrder::getUserId, userId)
                .eq(ContractOrder::getStatus, "CLOSED")
                .orderByDesc(ContractOrder::getExitTime);
        return contractOrderMapper.selectList(wrapper);
    }
}