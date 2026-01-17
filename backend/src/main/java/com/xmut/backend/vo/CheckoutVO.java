package com.xmut.backend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 结算请求VO
 */
@Data
@ApiModel("结算请求VO")
public class CheckoutVO {

    @ApiModelProperty("购物车项列表")
    private List<CheckoutItemVO> items;
}
