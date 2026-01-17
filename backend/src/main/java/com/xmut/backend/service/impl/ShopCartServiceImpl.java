package com.xmut.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xmut.backend.entity.ShopCart;
import com.xmut.backend.mapper.ShopCartMapper;
import com.xmut.backend.service.ShopCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

/**
 * 购物车Service实现类
 */
@Service
public class ShopCartServiceImpl implements ShopCartService {
    
    @Autowired
    private ShopCartMapper shopCartMapper;
    
    /**
     * 查询用户的所有购物车项
     */
    @Override
    public List<ShopCart> listByUserId(String userId) {
        QueryWrapper<ShopCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return shopCartMapper.selectList(queryWrapper);
    }
    
    /**
     * 添加商品到购物车
     */
    @Override
    public void addToCart(ShopCart shopCart) {
        // 查询该用户是否已经添加过该商品到购物车
        QueryWrapper<ShopCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", shopCart.getUserId());
        queryWrapper.eq("goods_id", shopCart.getGoodsId());
        ShopCart existingShopCart = shopCartMapper.selectOne(queryWrapper);
        
        if (existingShopCart != null) {
            // 如果已存在,则更新数量
            existingShopCart.setNumber(existingShopCart.getNumber() + shopCart.getNumber());
            shopCartMapper.updateById(existingShopCart);
        } else {
            // 如果不存在,则新增
            shopCart.setId(UUID.randomUUID().toString().replace("-", ""));
            shopCartMapper.insert(shopCart);
        }
    }
    
    /**
     * 更新购物车项数量
     */
    @Override
    public void updateNumber(String shopCartId, Integer number) {
        ShopCart shopCart = shopCartMapper.selectById(shopCartId);
        if (shopCart != null) {
            shopCart.setNumber(number);
            shopCartMapper.updateById(shopCart);
        }
    }
    
    /**
     * 删除购物车项
     */
    @Override
    public void deleteShopCart(String shopCartId) {
        shopCartMapper.deleteById(shopCartId);
    }
    
    /**
     * 清空用户购物车
     */
    @Override
    public void clearCart(String userId) {
        QueryWrapper<ShopCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        shopCartMapper.delete(queryWrapper);
    }
    
    /**
     * 批量删除购物车项
     */
    @Override
    public void deleteBatch(List<String> shopCartIds) {
        if (shopCartIds != null && !shopCartIds.isEmpty()) {
            shopCartMapper.deleteBatchIds(shopCartIds);
        }
    }
}