package com.campus.goodsmarket.controller;

import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.entity.Message;
import com.campus.goodsmarket.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "消息管理")
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @ApiOperation("发送消息")
    @PostMapping("/send")
    public Result<Void> send(@RequestParam Long receiverId,
                             @RequestParam(required = false) Long goodsId,
                             @RequestParam String content) {
        messageService.sendMessage(receiverId, goodsId, content);
        return Result.success();
    }

    @ApiOperation("获取会话消息")
    @GetMapping("/conversation/{otherUserId}")
    public Result<List<Message>> conversation(@PathVariable Long otherUserId) {
        List<Message> messages = messageService.getConversation(otherUserId);
        return Result.success(messages);
    }

    @ApiOperation("获取联系人ID列表")
    @GetMapping("/contacts")
    public Result<List<Long>> contacts() {
        List<Long> userIds = messageService.getContactUserIds();
        return Result.success(userIds);
    }

    @ApiOperation("获取未读消息数")
    @GetMapping("/unread-count")
    public Result<Integer> unreadCount() {
        int count = messageService.getUnreadCount();
        return Result.success(count);
    }
}
