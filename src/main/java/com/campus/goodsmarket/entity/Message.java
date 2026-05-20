package com.campus.goodsmarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("message")
@ApiModel(description = "消息实体")
public class Message {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("消息ID")
    private Long id;

    @ApiModelProperty("发送者ID")
    private Long senderId;

    @ApiModelProperty("接收者ID")
    private Long receiverId;

    @ApiModelProperty("关联商品ID")
    private Long goodsId;

    @ApiModelProperty("消息内容")
    private String content;

    @ApiModelProperty("是否已读 0未读 1已读")
    private Integer isRead;

    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @TableField(exist = false)
    @ApiModelProperty("发送者信息")
    private User sender;

    @TableField(exist = false)
    @ApiModelProperty("接收者信息")
    private User receiver;

    @TableField(exist = false)
    @ApiModelProperty("关联商品信息")
    private Goods goods;
}
