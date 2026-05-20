package com.campus.goodsmarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("goods")
@ApiModel(description = "商品实体")
public class Goods {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("商品ID")
    private Long id;

    @ApiModelProperty("商品标题")
    private String title;

    @ApiModelProperty("商品描述")
    private String description;

    @ApiModelProperty("售价")
    private BigDecimal price;

    @ApiModelProperty("原价")
    private BigDecimal originalPrice;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("卖家ID")
    private Long sellerId;

    @ApiModelProperty("图片地址，多个用逗号分隔")
    private String images;

    @ApiModelProperty("状态 0下架 1上架 2已售出")
    private Integer status;

    @ApiModelProperty("浏览次数")
    private Integer viewCount;

    @Version
    @ApiModelProperty("乐观锁版本号")
    private Integer version;

    @ApiModelProperty("审核状态 0待审核 1审核通过 2审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("审核意见")
    private String auditReason;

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
    @ApiModelProperty("卖家信息")
    private User seller;

    @TableField(exist = false)
    @ApiModelProperty("分类信息")
    private Category category;
}
