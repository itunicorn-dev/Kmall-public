package com.xmut.backend.controller;

import com.xmut.backend.entity.Goods;
import com.xmut.backend.entity.ShopCart;
import com.xmut.backend.entity.User;
import com.xmut.backend.service.GoodsService;
import com.xmut.backend.service.ShopCartService;
import com.xmut.backend.service.UserService;
import com.xmut.backend.utils.JwtUtil;
import com.xmut.backend.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车Controller
 */
@Api(tags = "购物车管理")
@RestController
@CrossOrigin
public class ShopCartController {
    
    @Autowired
    private ShopCartService shopCartService;
    
    @Autowired
    private GoodsService goodsService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 查询购物车列表
     */
    @ApiOperation("查询购物车列表")
    @PostMapping("/kmall/shopcart/list")
    public Map<String, Object> list(@RequestHeader("token") String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token并获取用户信息
            Result validateResult = JwtUtil.validateToken(token);
            if (!validateResult.getStatusCode().equals("200")) {
                result.put("statusCode", "401");
                result.put("message", "未登录或登录已过期");
                return result;
            }
            
            String userId = (String) validateResult.getData();
            User user = userService.getById(userId);
            
            if (user == null) {
                result.put("statusCode", "401");
                result.put("message", "用户不存在");
                return result;
            }
            
            // 查询用户的购物车
            List<ShopCart> shopCartList = shopCartService.listByUserId(user.getId());
            
            // 为每个购物车项填充商品信息
            for (ShopCart shopCart : shopCartList) {
                Goods goods = goodsService.getById(shopCart.getGoodsId());
                shopCart.setGoods(goods);
            }
            
            result.put("statusCode", "200");
            result.put("message", "查询成功");
            result.put("data", shopCartList);
        } catch (Exception e) {
            result.put("statusCode", "400");
            result.put("message", "查询失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 添加商品到购物车
     */
    @ApiOperation("添加商品到购物车")
    @PostMapping("/kmall/shopcart/add")
    public Map<String, Object> add(@RequestHeader("token") String token, @RequestBody ShopCart shopCart) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token并获取用户信息
            Result validateResult = JwtUtil.validateToken(token);
            if (!validateResult.getStatusCode().equals("200")) {
                result.put("statusCode", "401");
                result.put("message", "未登录或登录已过期");
                return result;
            }
            
            String userId = (String) validateResult.getData();
            User user = userService.getById(userId);
            
            if (user == null) {
                result.put("statusCode", "401");
                result.put("message", "用户不存在");
                return result;
            }
            
            // 验证商品是否存在
            Goods goods = goodsService.getById(shopCart.getGoodsId());
            if (goods == null) {
                result.put("statusCode", "400");
                result.put("message", "商品不存在");
                return result;
            }
            
            // 设置用户ID
            shopCart.setUserId(user.getId());
            
            // 添加到购物车
            shopCartService.addToCart(shopCart);
            
            result.put("statusCode", "200");
            result.put("message", "添加成功");
        } catch (Exception e) {
            result.put("statusCode", "400");
            result.put("message", "添加失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 更新购物车项数量
     */
    @ApiOperation("更新购物车项数量")
    @PostMapping("/kmall/shopcart/updateNumber")
    public Map<String, Object> updateNumber(@RequestHeader("token") String token, @RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token并获取用户信息
            Result validateResult = JwtUtil.validateToken(token);
            if (!validateResult.getStatusCode().equals("200")) {
                result.put("statusCode", "401");
                result.put("message", "未登录或登录已过期");
                return result;
            }
            
            String userId = (String) validateResult.getData();
            User user = userService.getById(userId);
            
            if (user == null) {
                result.put("statusCode", "401");
                result.put("message", "用户不存在");
                return result;
            }
            
            String shopCartId = (String) params.get("id");
            Integer number = Integer.parseInt(params.get("number").toString());
            
            if (number <= 0) {
                result.put("statusCode", "400");
                result.put("message", "数量必须大于0");
                return result;
            }
            
            // 更新数量
            shopCartService.updateNumber(shopCartId, number);
            
            result.put("statusCode", "200");
            result.put("message", "更新成功");
        } catch (Exception e) {
            result.put("statusCode", "400");
            result.put("message", "更新失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 删除购物车项
     */
    @ApiOperation("删除购物车项")
    @PostMapping("/kmall/shopcart/delete")
    public Map<String, Object> delete(@RequestHeader("token") String token, @RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token并获取用户信息
            Result validateResult = JwtUtil.validateToken(token);
            if (!validateResult.getStatusCode().equals("200")) {
                result.put("statusCode", "401");
                result.put("message", "未登录或登录已过期");
                return result;
            }
            
            String userId = (String) validateResult.getData();
            User user = userService.getById(userId);
            
            if (user == null) {
                result.put("statusCode", "401");
                result.put("message", "用户不存在");
                return result;
            }
            
            String shopCartId = (String) params.get("id");
            
            // 删除购物车项
            shopCartService.deleteShopCart(shopCartId);
            
            result.put("statusCode", "200");
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("statusCode", "400");
            result.put("message", "删除失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 清空购物车
     */
    @ApiOperation("清空购物车")
    @PostMapping("/kmall/shopcart/clear")
    public Map<String, Object> clear(@RequestHeader("token") String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token并获取用户信息
            Result validateResult = JwtUtil.validateToken(token);
            if (!validateResult.getStatusCode().equals("200")) {
                result.put("statusCode", "401");
                result.put("message", "未登录或登录已过期");
                return result;
            }
            
            String userId = (String) validateResult.getData();
            User user = userService.getById(userId);
            
            if (user == null) {
                result.put("statusCode", "401");
                result.put("message", "用户不存在");
                return result;
            }
            
            // 清空购物车
            shopCartService.clearCart(user.getId());
            
            result.put("statusCode", "200");
            result.put("message", "清空成功");
        } catch (Exception e) {
            result.put("statusCode", "400");
            result.put("message", "清空失败：" + e.getMessage());
        }
        
        return result;
    }
}