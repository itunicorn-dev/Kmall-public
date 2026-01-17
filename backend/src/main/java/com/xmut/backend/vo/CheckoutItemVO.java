package com.xmut.backend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 结算商品项VO
 */
@Data
@ApiModel("结算商品项VO")
public class CheckoutItemVO {

    @ApiModelProperty("购物车项ID")
    private String id;

    @ApiModelProperty("商品ID")
    private String goodsId;

    @ApiModelProperty("商品数量")
    private Integer number;

    @ApiModelProperty("商品所属店铺ID")
    private String shopId;
}
