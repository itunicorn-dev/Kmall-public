package com.xmut.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xmut.backend.entity.ShopCart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface ShopCartMapper extends BaseMapper<ShopCart> {
}