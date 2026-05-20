package com.campus.goodsmarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@TableName("category")
@ApiModel(description = "分类实体")
public class Category {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("分类ID")
    private Long id;

    @ApiModelProperty("分类名称")
    private String name;

    @ApiModelProperty("父分类ID")
    private Long parentId;

    @ApiModelProperty("排序")
    private Integer sort;

    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;

    @TableField(exist = false)
    @ApiModelProperty("子分类列表")
    private List<Category> children;
}

