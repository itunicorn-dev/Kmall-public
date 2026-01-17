package com.xmut.backend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 订单视图对象
 */
@Data
@ApiModel("订单视图对象")
public class OrderVO {

    @ApiModelProperty("订单ID")
    private String id;

    @ApiModelProperty("订单编号")
    private String no;

    @ApiModelProperty("用户ID")
    private String userId;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("订单总价")
    private Double totalPrice;

    @ApiModelProperty("订单状态")
    private Integer status;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("退单理由")
    private String refund;

    @ApiModelProperty("管理员退单审核结果")
    private String refundAdmin;

    @ApiModelProperty("订单取消原因")
    private String cancelReason;

    @ApiModelProperty("订单商品列表")
    private List<OrderItemVO> orderItems;
}