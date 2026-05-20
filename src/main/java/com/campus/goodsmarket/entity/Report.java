package com.campus.goodsmarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("report")
@ApiModel(description = "举报实体")
public class Report {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("举报ID")
    private Long id;

    @ApiModelProperty("举报人ID")
    private Long reporterId;

    @ApiModelProperty("被举报商品ID")
    private Long goodsId;

    @ApiModelProperty("举报原因")
    private String reason;

    @ApiModelProperty("详细描述")
    private String description;

    @ApiModelProperty("状态 0待处理 1已处理 2已驳回")
    private Integer status;

    @ApiModelProperty("处理结果")
    private String handleResult;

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
    @ApiModelProperty("举报人信息")
    private User reporter;

    @TableField(exist = false)
    @ApiModelProperty("被举报商品信息")
    private Goods goods;
}
