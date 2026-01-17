package com.xmut.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xmut.backend.entity.Order;
import com.xmut.backend.vo.OrderVO;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    List<Order> listByUserId(String userId);
    List<Order> listByShopId(String shopId);
    List<OrderVO> listOrderVO(List<Order> orderList);
    Map<String, Object> listByUserIdPage(String userId, Integer pageNum, Integer pageSize);
    Map<String, Object> listAllPage(Integer pageNum, Integer pageSize);
    Map<String, Object> listByShopIdsPage(List<String> shopIds, Integer pageNum, Integer pageSize);
}
