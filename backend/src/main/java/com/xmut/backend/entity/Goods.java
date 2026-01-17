package com.xmut.backend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商品表 goods
 */
@Data
@ApiModel("商品实体")
@TableName("goods")
public class Goods {

    @ApiModelProperty("商品ID")
    @TableId("id")
    private String id;

    @ApiModelProperty("商品名称")
    @TableField("name")
    private String name;

    @ApiModelProperty("商品价格")
    @TableField("price")
    private Double price;

    @ApiModelProperty("商品图片")
    @TableField("pic")
    private String pic;

    @ApiModelProperty("商品库存")
    @TableField("inventory")
    private Integer inventory;

    @ApiModelProperty("商店ID")
    @TableField("shop_id")
    private String shopId;

    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private String createTime;
}
