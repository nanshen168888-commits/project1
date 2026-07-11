package com.platform.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.system.dto.SendEmailRequest;
import com.platform.system.dto.SendMessageRequest;
import com.platform.system.entity.EmailLog;
import com.platform.system.entity.Message;
import com.platform.system.mapper.EmailLogMapper;
import com.platform.system.mapper.MessageMapper;
import com.platform.system.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final MessageMapper messageMapper;
    private final EmailLogMapper emailLogMapper;

    @Override
    @Transactional
    public boolean sendMessage(SendMessageRequest request) {
        Message message = new Message();
        message.setSenderId(0L);
        message.setSenderName("系统通知");
        message.setReceiverId(request.getReceiverId());
        message.setReceiverName(request.getReceiverName());
        message.setTitle(request.getTitle());
        message.setContent(request.getContent());
        message.setType(request.getType() != null ? request.getType() : "SYSTEM");
        message.setStatus("UNREAD");
        message.setPriority(request.getPriority() != null ? request.getPriority() : 0);

        return messageMapper.insert(message) > 0;
    }

    @Override
    @Transactional
    public boolean sendEmail(SendEmailRequest request) {
        EmailLog emailLog = new EmailLog();
        emailLog.setToEmail(request.getToEmail());
        emailLog.setToName(request.getToName());
        emailLog.setSubject(request.getSubject());
        emailLog.setContent(request.getContent());
        emailLog.setStatus("PENDING");
        emailLog.setRetryCount(0);
        emailLog.setType(request.getType() != null ? request.getType() : "NOTIFICATION");

        try {
            log.info("模拟发送邮件到: {}, 主题: {}", request.getToEmail(), request.getSubject());
            emailLog.setStatus("SENT");
            emailLog.setSendTime(LocalDateTime.now());
            emailLogMapper.insert(emailLog);
            return true;
        } catch (Exception e) {
            log.error("邮件发送失败: {}", e.getMessage());
            emailLog.setStatus("FAILED");
            emailLog.setErrorMsg(e.getMessage());
            emailLogMapper.insert(emailLog);
            return false;
        }
    }

    @Override
    public Map<String, Object> getUserMessages(Long userId, String status, Integer page, Integer size) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Message::getStatus, status);
        }

        wrapper.orderByDesc(Message::getCreateTime);

        if (page != null && size != null) {
            Page<Message> pageParam = new Page<>(page, size);
            Page<Message> result = messageMapper.selectPage(pageParam, wrapper);
            return toMap(result);
        }

        List<Message> list = messageMapper.selectList(wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", (long) list.size());
        return result;
    }

    @Override
    @Transactional
    public boolean markAsRead(Long messageId, Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getId, messageId)
                .eq(Message::getReceiverId, userId);
        Message message = messageMapper.selectOne(wrapper);

        if (message == null) {
            throw new RuntimeException("消息不存在或无权限");
        }

        int result = messageMapper.markAsRead(messageId);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getStatus, "UNREAD");

        List<Message> messages = messageMapper.selectList(wrapper);
        if (messages.isEmpty()) {
            return true;
        }

        for (Message message : messages) {
            messageMapper.markAsRead(message.getId());
        }
        return true;
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getStatus, "UNREAD");
        Long count = messageMapper.selectCount(wrapper);
        return count.intValue();
    }

    private Map<String, Object> toMap(Page<Message> page) {
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        result.put("page", page.getCurrent());
        result.put("size", page.getSize());
        result.put("pages", page.getPages());
        return result;
    }
}