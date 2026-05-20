package com.campus.goodsmarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_order")
@ApiModel(description = "订单实体")
public class Order {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("订单ID")
    private Long id;

    @ApiModelProperty("订单编号")
    private String orderNo;

    @ApiModelProperty("商品ID")
    private Long goodsId;

    @ApiModelProperty("买家ID")
    private Long buyerId;

    @ApiModelProperty("卖家ID")
    private Long sellerId;

    @ApiModelProperty("交易价格")
    private BigDecimal price;

    @ApiModelProperty("状态 0待支付 1已支付 2已完成 3已取消")
    private Integer status;

    @ApiModelProperty("支付时间")
    private LocalDateTime payTime;

    @ApiModelProperty("完成时间")
    private LocalDateTime completeTime;

    @ApiModelProperty("取消时间")
    private LocalDateTime cancelTime;

    @ApiModelProperty("取消原因")
    private String cancelReason;

    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    @ApiModelProperty("商品信息")
    private Goods goods;

    @TableField(exist = false)
    @ApiModelProperty("买家信息")
    private User buyer;

    @TableField(exist = false)
    @ApiModelProperty("卖家信息")
    private User seller;
}
