package com.platform.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.contract.entity.ContractOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 合约订单 Mapper 接口
 */
@Mapper
public interface ContractOrderMapper extends BaseMapper<ContractOrder> {

    /**
     * 查询用户持仓订单（使用注解方式）
     */
    @Select("SELECT id, user_id, symbol, side, quantity, entry_price, " +
            "current_price, exit_price, leverage, margin, pnl, status, " +
            "exit_time, is_deleted, create_time, update_time " +
            "FROM contract_order " +
            "WHERE is_deleted = 0 AND user_id = #{userId} AND status = #{status} " +
            "ORDER BY create_time DESC")
    List<ContractOrder> selectOrdersByUserAndStatus(@Param("userId") Long userId,
                                                    @Param("status") String status);

    /**
     * 查询用户持仓订单（使用 XML 方式，在 ContractOrderMapper.xml 中定义）
     */
    List<ContractOrder> getOpenOrders(@Param("userId") Long userId);
}