package com.platform.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.system.dto.SendEmailRequest;
import com.platform.system.dto.SendMessageRequest;
import com.platform.system.entity.Message;

import java.util.Map;

public interface MessageService extends IService<Message> {

    /**
     * 发送站内消息
     */
    boolean sendMessage(SendMessageRequest request);

    /**
     * 发送邮件
     */
    boolean sendEmail(SendEmailRequest request);

    /**
     * 获取用户消息列表
     */
    Map<String, Object> getUserMessages(Long userId, String status, Integer page, Integer size);

    /**
     * 标记消息为已读
     */
    boolean markAsRead(Long messageId, Long userId);

    /**
     * 标记所有消息为已读
     */
    boolean markAllAsRead(Long userId);

    /**
     * 获取未读消息数量
     */
    int getUnreadCount(Long userId);
}