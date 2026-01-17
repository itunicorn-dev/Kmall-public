package com.xmut.backend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 订单商品视图对象
 */
@Data
@ApiModel("订单商品视图对象")
public class OrderItemVO {

    @ApiModelProperty("订单物品ID")
    private String id;

    @ApiModelProperty("订单ID")
    private String orderId;

    @ApiModelProperty("商品ID")
    private String goodsId;

    @ApiModelProperty("物品数量")
    private Integer number;

    @ApiModelProperty("商品名称")
    private String goodsName;

    @ApiModelProperty("商品价格")
    private Double goodsPrice;

    @ApiModelProperty("商品图片")
    private String goodsPic;

    @ApiModelProperty("商品所属店铺ID")
    private String shopId;

    @ApiModelProperty("商品所属店铺名称")
    private String shopName;
}