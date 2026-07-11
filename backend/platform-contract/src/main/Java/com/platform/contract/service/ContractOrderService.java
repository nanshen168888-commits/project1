package com.platform.contract.service;

import com.platform.contract.dto.OrderRequest;
import com.platform.contract.entity.ContractOrder;

import java.util.List;

public interface ContractOrderService {

    /**
     * 开仓
     */
    ContractOrder openOrder(OrderRequest request);

    /**
     * 平仓
     */
    ContractOrder closeOrder(Long orderId);

    /**
     * 获取用户持仓（未平仓）
     */
    List<ContractOrder> getOpenOrders(Long userId);

    /**
     * 获取用户历史订单（已平仓）
     */
    List<ContractOrder> getClosedOrders(Long userId);
}