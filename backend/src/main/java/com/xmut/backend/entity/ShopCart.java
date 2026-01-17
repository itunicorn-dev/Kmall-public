package com.xmut.backend.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;

/**
 * 购物车实体类
 */
@Data
@ApiModel("购物车实体")
@TableName("shopcart")
public class ShopCart {
    @ApiModelProperty("购物车ID")
    @TableId("id")
    private String id;
    
    @ApiModelProperty("用户ID")
    @TableField("user_id")
    private String userId;
    
    @ApiModelProperty("商品ID")
    @TableField("goods_id")
    private String goodsId;
    
    @ApiModelProperty("商品数量")
    @TableField("number")
    private Integer number;
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private String createTime;
    
    @ApiModelProperty("商品信息(不映射到数据库)")
    @TableField(exist = false)
    private Goods goods;
}