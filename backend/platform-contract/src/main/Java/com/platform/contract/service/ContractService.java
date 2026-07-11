package com.platform.contract.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.contract.dto.ContractCreateRequest;
import com.platform.contract.dto.ContractSignRequest;
import com.platform.contract.dto.ContractUpdateRequest;
import com.platform.contract.entity.Contract;

public interface ContractService extends IService<Contract> {

    /**
     * 创建合约
     */
    boolean createContract(ContractCreateRequest request);

    /**
     * 更新合约
     */
    boolean updateContract(Long id, ContractUpdateRequest request);

    /**
     * 签署合约
     */
    boolean signContract(ContractSignRequest request);

    /**
     * 取消合约
     */
    boolean cancelContract(Long id, String remark);

    /**
     * 获取合约详情
     */
    Contract getContractDetail(Long id);

    /**
     * 获取用户相关合约列表
     */
    Object getUserContracts(Long userId, String status);
}