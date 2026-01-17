package com.xmut.backend.service;

import com.xmut.backend.entity.ShopCart;
import java.util.List;

/**
 * 购物车Service接口
 */
public interface ShopCartService {

    // 查询用户的所有购物车项
    List<ShopCart> listByUserId(String userId);
    
    // 添加商品到购物车
    void addToCart(ShopCart shopCart);
    
    // 更新购物车项数量
    void updateNumber(String shopCartId, Integer number);
    
    // 删除购物车项
    void deleteShopCart(String shopCartId);
    
    // 清空用户购物车
    void clearCart(String userId);
    
    // 批量删除购物车项
    void deleteBatch(List<String> shopCartIds);
}