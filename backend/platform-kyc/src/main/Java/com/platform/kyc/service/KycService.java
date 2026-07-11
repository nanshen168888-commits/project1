package com.platform.kyc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.kyc.dto.KycAuditRequest;
import com.platform.kyc.dto.KycSubmitRequest;
import com.platform.kyc.entity.KycInfo;

import java.util.Map;

public interface KycService extends IService<KycInfo> {

    /**
     * 提交 KYC 申请
     */
    boolean submitKyc(KycSubmitRequest request);

    /**
     * 审核 KYC
     */
    boolean auditKyc(KycAuditRequest request);

    /**
     * 获取用户 KYC 状态
     */
    KycInfo getUserKycStatus(Long userId);

    /**
     * 获取待审核列表
     */
    Map<String, Object> getPendingList();

    /**
     * 获取所有 KYC 列表
     */
    Map<String, Object> getKycList(String status);
}