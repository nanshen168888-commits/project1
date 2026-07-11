package com.platform.payment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.payment.dto.PaymentRequest;
import com.platform.payment.dto.PaymentResponse;
import com.platform.payment.entity.PaymentOrder;

import java.util.Map;

public interface PaymentService extends IService<PaymentOrder> {

    /**
     * 创建支付订单
     */
    PaymentResponse createPayment(PaymentRequest request);

    /**
     * 支付回调处理
     */
    boolean handleCallback(String orderNo, String transactionId, String status, String data, String ip);

    /**
     * 查询支付状态
     */
    PaymentOrder getPaymentStatus(String orderNo);

    /**
     * 取消支付
     */
    boolean cancelPayment(String orderNo);

    /**
     * 获取用户支付记录
     */
    Map<String, Object> getUserPayments(Long userId, String status);
}