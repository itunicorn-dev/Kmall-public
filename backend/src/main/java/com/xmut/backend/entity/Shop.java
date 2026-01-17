package com.xmut.backend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商店表 shop
 */
@Data
@TableName("shop")
@ApiModel(value = "Shop对象", description = "商店表")
public class Shop {

    @ApiModelProperty(value = "商店ID")
    @TableId("id")
    private String id;

    @ApiModelProperty(value = "商店名字")
    @TableField("shopname")
    private String shopname;

    @ApiModelProperty(value = "商店地址")
    @TableField("address")
    private String address;

    @ApiModelProperty(value = "联系电话")
    @TableField("telephone")
    private String telephone;

    @ApiModelProperty(value = "所属信息管理员ID")
    @TableField("user_id")
    private String userId;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private String createTime;

    @ApiModelProperty(value = "管理员用户名（非字段，仅用于返回前端）")
    @TableField(exist = false)
    private String username;
}
