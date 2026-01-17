package com.xmut.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xmut.backend.entity.Order;
import com.xmut.backend.vo.OrderItemVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT oi.id, oi.order_id, oi.goods_id, oi.number, " +
            "g.name as goods_name, g.price as goods_price, g.pic as goods_pic, g.shop_id, " +
            "s.shopname as shop_name " +
            "FROM order_item oi " +
            "LEFT JOIN goods g ON oi.goods_id = g.id " +
            "LEFT JOIN shop s ON g.shop_id = s.id " +
            "WHERE oi.order_id = #{orderId}")
    List<OrderItemVO> listOrderItemVOByOrderId(@Param("orderId") String orderId);
}
