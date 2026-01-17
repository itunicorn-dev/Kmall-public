package com.xmut.backend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 订单物品表 order_item
 */
@Data
@ApiModel("订单物品实体")
@TableName("order_item")
public class OrderItem {

    @ApiModelProperty("订单物品ID")
    @TableId("id")
    private String id;

    @ApiModelProperty("订单ID")
    @TableField("order_id")
    private String orderId;

    @ApiModelProperty("商品ID")
    @TableField("goods_id")
    private String goodsId;

    @ApiModelProperty("物品数量")
    @TableField("number")
    private Integer number;
}
