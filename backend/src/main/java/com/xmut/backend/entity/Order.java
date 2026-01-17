package com.xmut.backend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 订单表 order
 */
@Data
@ApiModel("订单实体")
@TableName("`order`")
public class Order {

    @ApiModelProperty("订单ID")
    @TableId("id")
    private String id;

    @ApiModelProperty("订单编号")
    @TableField("no")
    private String no;

    @ApiModelProperty("用户ID")
    @TableField("user_id")
    private String userId;

    @ApiModelProperty("订单总价")
    @TableField("total_price")
    private Double totalPrice;

    @ApiModelProperty("订单状态")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private String createTime;

    @ApiModelProperty("退单理由")
    @TableField("refund")
    private String refund;

    @ApiModelProperty("管理员退单审核结果")
    @TableField("refund_admin")
    private String refundAdmin;

    @ApiModelProperty("订单取消原因")
    @TableField("cancel_reason")
    private String cancelReason;
}
