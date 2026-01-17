package com.xmut.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xmut.backend.entity.Goods;
import com.xmut.backend.entity.Order;
import com.xmut.backend.entity.OrderItem;
import com.xmut.backend.entity.User;
import com.xmut.backend.mapper.GoodsMapper;
import com.xmut.backend.mapper.OrderItemMapper;
import com.xmut.backend.mapper.OrderMapper;
import com.xmut.backend.mapper.UserMapper;
import com.xmut.backend.service.OrderService;
import com.xmut.backend.vo.OrderItemVO;
import com.xmut.backend.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Order> listByUserId(String userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return this.list(queryWrapper);
    }

    @Override
    public List<Order> listByShopId(String shopId) {
        // 第一步：查询该店铺的所有商品
        // 创建查询条件对象
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        // 设置查询条件：shop_id等于传入的店铺ID
        goodsQueryWrapper.eq("shop_id", shopId);
        // 执行查询，获取该店铺的所有商品列表
        List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);

        // 第二步：查询这些商品对应的所有订单物品
        // 创建一个列表，用于存储所有订单ID（去重）
        List<String> orderIds = new ArrayList<>();
        // 遍历该店铺的每一个商品
        for (Goods goods : goodsList) {
            // 创建查询条件对象，用于查询订单物品
            QueryWrapper<OrderItem> orderItemQueryWrapper = new QueryWrapper<>();
            // 设置查询条件：goods_id等于当前商品的ID
            orderItemQueryWrapper.eq("goods_id", goods.getId());
            // 执行查询，获取该商品对应的所有订单物品
            List<OrderItem> orderItems = orderItemMapper.selectList(orderItemQueryWrapper);
            // 遍历每一个订单物品
            for (OrderItem orderItem : orderItems) {
                // 如果订单ID还没有被添加到列表中，则添加进去（去重）
                if (!orderIds.contains(orderItem.getOrderId())) {
                    orderIds.add(orderItem.getOrderId());
                }
            }
        }

        // 第三步：根据订单物品获取所有订单
        // 创建一个列表，用于存储所有订单对象
        List<Order> orders = new ArrayList<>();
        // 遍历每一个订单ID
        for (String orderId : orderIds) {
            // 根据订单ID查询订单详情
            Order order = this.getById(orderId);
            // 如果订单存在，则添加到订单列表中
            if (order != null) {
                orders.add(order);
            }
        }

        // 返回该店铺的所有订单列表
        return orders;
    }

    @Override
    public List<OrderVO> listOrderVO(List<Order> orderList) {
        List<OrderVO> orderVOList = new ArrayList<>(); // 创建返回列表

        // 遍历订单列表
        for (Order order : orderList) {
            // 创建OrderVO对象并设置基本信息，将Order实体的所有属性值复制到OrderVO对象中
            OrderVO orderVO = new OrderVO();
            orderVO.setId(order.getId());
            orderVO.setNo(order.getNo());
            orderVO.setUserId(order.getUserId());
            orderVO.setTotalPrice(order.getTotalPrice());
            orderVO.setStatus(order.getStatus());
            orderVO.setCreateTime(order.getCreateTime());
            orderVO.setRefund(order.getRefund());
            orderVO.setRefundAdmin(order.getRefundAdmin());
            orderVO.setCancelReason(order.getCancelReason());

            // 查询用户信息，设置用户名
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                orderVO.setUserName(user.getUsername());
            }

            List<OrderItemVO> orderItemVOList = baseMapper.listOrderItemVOByOrderId(order.getId()); // // 查询订单商品信息
            orderVO.setOrderItems(orderItemVOList); // 将订单商品列表设置到OrderVO
            orderVOList.add(orderVO); // 将组装好的OrderVO对象添加到返回列表中
        }

        return orderVOList;
    }

    @Override
    public Map<String, Object> listByUserIdPage(String userId, Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<Order> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        // 按创建时间降序排序，实现最新订单在前
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        Page<Order> orderPage = this.page(page, queryWrapper);
        
        // 转换为OrderVO
        List<OrderVO> orderVOList = listOrderVO(orderPage.getRecords());
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", orderVOList);
        result.put("total", orderPage.getTotal());
        result.put("size", orderPage.getSize());
        result.put("current", orderPage.getCurrent());
        result.put("pages", orderPage.getPages());
        
        return result;
    }

    @Override
    public Map<String, Object> listAllPage(Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<Order> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        // 按创建时间降序排序，实现最新订单在前
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        Page<Order> orderPage = this.page(page, queryWrapper);
        
        // 转换为OrderVO
        List<OrderVO> orderVOList = listOrderVO(orderPage.getRecords());
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", orderVOList);
        result.put("total", orderPage.getTotal());
        result.put("size", orderPage.getSize());
        result.put("current", orderPage.getCurrent());
        result.put("pages", orderPage.getPages());
        
        return result;
    }

    @Override
    public Map<String, Object> listByShopIdsPage(List<String> shopIds, Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<Order> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        // 查询这些店铺的商品对应的订单
        // 需要通过订单物品来关联店铺
        // 先查询这些店铺的所有商品ID
        List<String> goodsIds = new ArrayList<>();
        for (String shopId : shopIds) {
            QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
            goodsQueryWrapper.eq("shop_id", shopId);
            List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);
            for (Goods goods : goodsList) {
                if (!goodsIds.contains(goods.getId())) {
                    goodsIds.add(goods.getId());
                }
            }
        }
        
        // 查询这些商品对应的订单ID
        List<String> orderIds = new ArrayList<>();
        for (String goodsId : goodsIds) {
            QueryWrapper<OrderItem> orderItemQueryWrapper = new QueryWrapper<>();
            orderItemQueryWrapper.eq("goods_id", goodsId);
            List<OrderItem> orderItems = orderItemMapper.selectList(orderItemQueryWrapper);
            for (OrderItem orderItem : orderItems) {
                if (!orderIds.contains(orderItem.getOrderId())) {
                    orderIds.add(orderItem.getOrderId());
                }
            }
        }
        
        // 如果没有订单，返回空结果
        if (orderIds.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("records", new ArrayList<>());
            result.put("total", 0);
            result.put("size", pageSize);
            result.put("current", pageNum);
            result.put("pages", 0);
            return result;
        }
        
        // 查询这些订单（分页）
        queryWrapper.in("id", orderIds);
        // 按创建时间降序排序，实现最新订单在前
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        Page<Order> orderPage = this.page(page, queryWrapper);
        
        // 转换为OrderVO
        List<OrderVO> orderVOList = listOrderVO(orderPage.getRecords());
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", orderVOList);
        result.put("total", orderPage.getTotal());
        result.put("size", orderPage.getSize());
        result.put("current", orderPage.getCurrent());
        result.put("pages", orderPage.getPages());
        
        return result;
    }
}
