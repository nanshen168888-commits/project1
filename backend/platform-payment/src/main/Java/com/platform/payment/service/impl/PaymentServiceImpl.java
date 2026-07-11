package com.platform.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.payment.dto.PaymentRequest;
import com.platform.payment.dto.PaymentResponse;
import com.platform.payment.entity.PaymentCallbackLog;
import com.platform.payment.entity.PaymentOrder;
import com.platform.payment.mapper.PaymentCallbackLogMapper;
import com.platform.payment.mapper.PaymentOrderMapper;
import com.platform.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentOrderMapper, PaymentOrder> implements PaymentService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentCallbackLogMapper paymentCallbackLogMapper;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        // 生成订单编号
        String orderNo = "PAY" + LocalDateTime.now().format(DATE_FORMAT) + System.currentTimeMillis() % 10000;

        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(orderNo);
        order.setUserId(request.getUserId());
        order.setAmount(request.getAmount());
        order.setCurrency(request.getCurrency() != null ? request.getCurrency() : "CNY");
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus("PENDING");
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        order.setRemark(request.getRemark());

        paymentOrderMapper.insert(order);

        // 模拟支付链接（实际项目调用第三方支付接口）
        String payUrl = "https://pay.example.com/pay?orderNo=" + orderNo;

        return new PaymentResponse(
                order.getId(),
                orderNo,
                "PENDING",
                order.getAmount(),
                payUrl
        );
    }

    @Override
    @Transactional
    public boolean handleCallback(String orderNo, String transactionId, String status, String data, String ip) {
        // 记录回调日志
        PaymentCallbackLog callbackLog = new PaymentCallbackLog();
        callbackLog.setOrderNo(orderNo);
        callbackLog.setTransactionId(transactionId);
        callbackLog.setCallbackData(data);
        callbackLog.setIp(ip);

        try {
            // 查询订单
            LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PaymentOrder::getOrderNo, orderNo);
            PaymentOrder order = paymentOrderMapper.selectOne(wrapper);

            if (order == null) {
                callbackLog.setStatus("FAILED");
                callbackLog.setErrorMsg("订单不存在");
                paymentCallbackLogMapper.insert(callbackLog);
                return false;
            }

            if (!"PENDING".equals(order.getStatus())) {
                callbackLog.setStatus("FAILED");
                callbackLog.setErrorMsg("订单状态异常：" + order.getStatus());
                paymentCallbackLogMapper.insert(callbackLog);
                return false;
            }

            if ("SUCCESS".equals(status) || "PAID".equals(status)) {
                order.setStatus("PAID");
                order.setPayTime(LocalDateTime.now());
                order.setTransactionId(transactionId);
                order.setCallbackData(data);
                paymentOrderMapper.updateById(order);

                callbackLog.setStatus("SUCCESS");
                paymentCallbackLogMapper.insert(callbackLog);

                // TODO: 支付成功后的业务处理（如充值钱包）
                // walletService.recharge(order.getUserId(), order.getAmount());

                return true;
            } else {
                order.setStatus("FAILED");
                order.setCallbackData(data);
                paymentOrderMapper.updateById(order);

                callbackLog.setStatus("FAILED");
                callbackLog.setErrorMsg("支付状态异常：" + status);
                paymentCallbackLogMapper.insert(callbackLog);
                return false;
            }
        } catch (Exception e) {
            callbackLog.setStatus("FAILED");
            callbackLog.setErrorMsg(e.getMessage());
            paymentCallbackLogMapper.insert(callbackLog);
            throw e;
        }
    }

    @Override
    public PaymentOrder getPaymentStatus(String orderNo) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getOrderNo, orderNo);
        return paymentOrderMapper.selectOne(wrapper);
    }

    @Override
    @Transactional
    public boolean cancelPayment(String orderNo) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getOrderNo, orderNo);
        PaymentOrder order = paymentOrderMapper.selectOne(wrapper);

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不能取消");
        }

        order.setStatus("CANCELLED");
        return paymentOrderMapper.updateById(order) > 0;
    }

    @Override
    public Map<String, Object> getUserPayments(Long userId, String status) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getUserId, userId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(PaymentOrder::getStatus, status);
        }

        wrapper.orderByDesc(PaymentOrder::getCreateTime);
        List<PaymentOrder> list = paymentOrderMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }
}