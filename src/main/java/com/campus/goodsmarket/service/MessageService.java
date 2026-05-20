package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {

    boolean sendMessage(Long receiverId, Long goodsId, String content);

    List<Message> getConversation(Long otherUserId);

    List<Long> getContactUserIds();

    int getUnreadCount();
}
