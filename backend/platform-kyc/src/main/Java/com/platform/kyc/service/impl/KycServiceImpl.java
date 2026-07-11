package com.platform.kyc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.kyc.dto.KycAuditRequest;
import com.platform.kyc.dto.KycSubmitRequest;
import com.platform.kyc.entity.KycAuditLog;
import com.platform.kyc.entity.KycInfo;
import com.platform.kyc.mapper.KycAuditLogMapper;
import com.platform.kyc.mapper.KycInfoMapper;
import com.platform.kyc.service.KycService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KycServiceImpl extends ServiceImpl<KycInfoMapper, KycInfo> implements KycService {

    private final KycInfoMapper kycInfoMapper;
    private final KycAuditLogMapper kycAuditLogMapper;

    @Override
    @Transactional
    public boolean submitKyc(KycSubmitRequest request) {
        // 检查是否已提交
        LambdaQueryWrapper<KycInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KycInfo::getUserId, request.getUserId());
        KycInfo existing = kycInfoMapper.selectOne(wrapper);

        if (existing != null) {
            throw new RuntimeException("您已提交 KYC 申请，请等待审核");
        }

        // 创建 KYC 记录
        KycInfo kycInfo = new KycInfo();
        kycInfo.setUserId(request.getUserId());
        kycInfo.setRealName(request.getRealName());
        kycInfo.setIdCardNo(request.getIdCardNo());
        kycInfo.setIdCardFront(request.getIdCardFront());
        kycInfo.setIdCardBack(request.getIdCardBack());
        kycInfo.setSelfiePhoto(request.getSelfiePhoto());
        kycInfo.setCountry(request.getCountry());
        kycInfo.setNationality(request.getNationality());
        kycInfo.setGender(request.getGender());
        kycInfo.setBirthDate(request.getBirthDate());
        kycInfo.setAddress(request.getAddress());
        kycInfo.setStatus("PENDING");
        kycInfo.setSubmitTime(LocalDateTime.now());

        boolean saved = kycInfoMapper.insert(kycInfo) > 0;

        if (saved) {
            // 记录日志
            KycAuditLog log = new KycAuditLog();
            log.setKycId(kycInfo.getId());
            log.setUserId(request.getUserId());
            log.setAction("SUBMIT");
            log.setStatus("PENDING");
            log.setRemark("提交 KYC 申请");
            kycAuditLogMapper.insert(log);
        }

        return saved;
    }

    @Override
    @Transactional
    public boolean auditKyc(KycAuditRequest request) {
        KycInfo kycInfo = kycInfoMapper.selectById(request.getKycId());
        if (kycInfo == null) {
            throw new RuntimeException("KYC 申请不存在");
        }

        if (!"PENDING".equals(kycInfo.getStatus())) {
            throw new RuntimeException("该申请已审核，请勿重复操作");
        }

        if ("APPROVE".equals(request.getAction())) {
            kycInfo.setStatus("APPROVED");
            kycInfo.setRejectReason(null);
        } else if ("REJECT".equals(request.getAction())) {
            kycInfo.setStatus("REJECTED");
            if (request.getRejectReason() == null || request.getRejectReason().isEmpty()) {
                throw new RuntimeException("拒绝时必须填写拒绝原因");
            }
            kycInfo.setRejectReason(request.getRejectReason());
        } else {
            throw new RuntimeException("无效的操作");
        }

        kycInfo.setAuditTime(LocalDateTime.now());
        kycInfo.setAuditorId(request.getAuditorId());
        kycInfo.setAuditorName(request.getAuditorName());
        kycInfo.setRemark(request.getRemark());

        boolean updated = kycInfoMapper.updateById(kycInfo) > 0;

        if (updated) {
            // 记录日志
            KycAuditLog log = new KycAuditLog();
            log.setKycId(kycInfo.getId());
            log.setUserId(kycInfo.getUserId());
            log.setAuditorId(request.getAuditorId());
            log.setAuditorName(request.getAuditorName());
            log.setAction(request.getAction());
            log.setStatus(kycInfo.getStatus());
            log.setRemark(request.getRemark());
            kycAuditLogMapper.insert(log);
        }

        return updated;
    }

    @Override
    public KycInfo getUserKycStatus(Long userId) {
        LambdaQueryWrapper<KycInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KycInfo::getUserId, userId);
        return kycInfoMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, Object> getPendingList() {
        LambdaQueryWrapper<KycInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KycInfo::getStatus, "PENDING")
                .orderByAsc(KycInfo::getCreateTime);
        List<KycInfo> list = kycInfoMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }

    @Override
    public Map<String, Object> getKycList(String status) {
        LambdaQueryWrapper<KycInfo> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(KycInfo::getStatus, status);
        }
        wrapper.orderByDesc(KycInfo::getCreateTime);
        List<KycInfo> list = kycInfoMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }
}