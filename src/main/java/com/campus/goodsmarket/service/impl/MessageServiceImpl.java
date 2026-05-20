package com.campus.goodsmarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.common.UserContext;
import com.campus.goodsmarket.entity.Message;
import com.campus.goodsmarket.entity.User;
import com.campus.goodsmarket.mapper.MessageMapper;
import com.campus.goodsmarket.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendMessage(Long receiverId, Long goodsId, String content) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        Message message = new Message();
        message.setSenderId(currentUser.getId());
        message.setReceiverId(receiverId);
        message.setGoodsId(goodsId);
        message.setContent(content);
        message.setIsRead(0);
        return save(message);
    }

    @Override
    public List<Message> getConversation(Long otherUserId) {
        Long userId = UserContext.getCurrentUserId();
        List<Message> messages = baseMapper.selectConversation(userId, otherUserId);
        LambdaQueryWrapper<Message> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getSenderId, otherUserId)
                .eq(Message::getIsRead, 0);
        Message update = new Message();
        update.setIsRead(1);
        update(update, updateWrapper);
        return messages;
    }

    @Override
    public List<Long> getContactUserIds() {
        Long userId = UserContext.getCurrentUserId();
        return baseMapper.selectContactUserIds(userId);
    }

    @Override
    public int getUnreadCount() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return 0;
        }
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0);
        return (int) count(wrapper);
    }
}
