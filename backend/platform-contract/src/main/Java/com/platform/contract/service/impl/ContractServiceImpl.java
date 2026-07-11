package com.platform.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.contract.dto.ContractCreateRequest;
import com.platform.contract.dto.ContractSignRequest;
import com.platform.contract.dto.ContractUpdateRequest;
import com.platform.contract.entity.Contract;
import com.platform.contract.entity.ContractSignLog;
import com.platform.contract.mapper.ContractMapper;
import com.platform.contract.mapper.ContractSignLogMapper;
import com.platform.contract.service.ContractService;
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
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

    private final ContractMapper contractMapper;
    private final ContractSignLogMapper contractSignLogMapper;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    @Transactional
    public boolean createContract(ContractCreateRequest request) {
        // 生成合约编号
        String contractNo = "CT" + LocalDateTime.now().format(DATE_FORMAT) + System.currentTimeMillis() % 10000;

        Contract contract = new Contract();
        contract.setContractNo(contractNo);
        contract.setTitle(request.getTitle());
        contract.setContent(request.getContent());
        contract.setPartyA(request.getPartyA());
        contract.setPartyAName(request.getPartyAName());
        contract.setPartyB(request.getPartyB());
        contract.setPartyBName(request.getPartyBName());
        contract.setAmount(request.getAmount());
        contract.setStatus("DRAFT");
        contract.setRemark(request.getRemark());

        return contractMapper.insert(contract) > 0;
    }

    @Override
    @Transactional
    public boolean updateContract(Long id, ContractUpdateRequest request) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new RuntimeException("合约不存在");
        }

        // 只有草稿状态的合约可以修改
        if (!"DRAFT".equals(contract.getStatus())) {
            throw new RuntimeException("只有草稿状态的合约可以修改");
        }

        contract.setTitle(request.getTitle());
        contract.setContent(request.getContent());
        contract.setAmount(request.getAmount());
        contract.setRemark(request.getRemark());

        return contractMapper.updateById(contract) > 0;
    }

    @Override
    @Transactional
    public boolean signContract(ContractSignRequest request) {
        Contract contract = contractMapper.selectById(request.getContractId());
        if (contract == null) {
            throw new RuntimeException("合约不存在");
        }

        // 检查合约状态
        if (!"DRAFT".equals(contract.getStatus()) && !"PENDING".equals(contract.getStatus())) {
            throw new RuntimeException("当前状态不能签署");
        }

        // 检查用户是否有权签署（甲方或乙方）
        if (!contract.getPartyA().equals(request.getUserId()) && !contract.getPartyB().equals(request.getUserId())) {
            throw new RuntimeException("您不是该合约的签署方");
        }

        // 创建签署记录
        ContractSignLog signLog = new ContractSignLog();
        signLog.setContractId(contract.getId());
        signLog.setContractNo(contract.getContractNo());
        signLog.setUserId(request.getUserId());
        signLog.setUserName(request.getUserId().equals(contract.getPartyA()) ? contract.getPartyAName() : contract.getPartyBName());
        signLog.setSignType(request.getSignType());
        signLog.setSignStatus("SIGNED");
        signLog.setSignTime(LocalDateTime.now());
        signLog.setRemark(request.getRemark());
        contractSignLogMapper.insert(signLog);

        // 检查是否双方都已签署
        LambdaQueryWrapper<ContractSignLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContractSignLog::getContractId, contract.getId())
                .eq(ContractSignLog::getSignStatus, "SIGNED");
        Long signedCount = contractSignLogMapper.selectCount(wrapper);

        if (signedCount >= 2) {
            // 双方都已签署，更新合约状态
            contract.setStatus("SIGNED");
            contract.setSignTime(LocalDateTime.now());
            contract.setEffectiveTime(LocalDateTime.now());
        } else {
            // 只有一方签署
            contract.setStatus("PENDING");
        }

        return contractMapper.updateById(contract) > 0;
    }

    @Override
    @Transactional
    public boolean cancelContract(Long id, String remark) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new RuntimeException("合约不存在");
        }

        // 只有草稿或待签署状态的合约可以取消
        if (!"DRAFT".equals(contract.getStatus()) && !"PENDING".equals(contract.getStatus())) {
            throw new RuntimeException("当前状态不能取消");
        }

        contract.setStatus("CANCELLED");
        contract.setRemark(remark);
        return contractMapper.updateById(contract) > 0;
    }

    @Override
    public Contract getContractDetail(Long id) {
        return contractMapper.selectById(id);
    }

    @Override
    public Map<String, Object> getUserContracts(Long userId, String status) {
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getPartyA, userId)
                .or()
                .eq(Contract::getPartyB, userId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Contract::getStatus, status);
        }

        List<Contract> list = contractMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }
}