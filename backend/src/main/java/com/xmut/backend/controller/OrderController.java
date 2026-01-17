package com.xmut.backend.controller;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xmut.backend.entity.Goods;
import com.xmut.backend.entity.Order;
import com.xmut.backend.entity.OrderItem;
import com.xmut.backend.entity.Shop;
import com.xmut.backend.entity.User;
import com.xmut.backend.service.GoodsService;
import com.xmut.backend.service.OrderItemService;
import com.xmut.backend.service.OrderService;
import com.xmut.backend.service.ShopCartService;
import com.xmut.backend.service.ShopService;
import com.xmut.backend.service.UserService;
import com.xmut.backend.utils.JwtUtil;
import com.xmut.backend.utils.Result;
import com.xmut.backend.vo.CheckoutItemVO;
import com.xmut.backend.vo.CheckoutVO;
import com.xmut.backend.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * @ClassName OrderController
 * @Description: 订单控制器
 */
@RestController
@RequestMapping("/kmall/order")
@Api(tags = "OrderController :订单控制器")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ShopService shopService;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private ShopCartService shopCartService;

    @ApiOperation(value = "查询订单列表")
    @PostMapping("/list")
    public Result list(@RequestBody Map<String, Object> params, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        // token验证
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        // 获取用户信息
        String userId = (String) validateResult.getData();
        User user = userService.getById(userId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        // 获取分页参数
        Integer pageNum = (Integer) params.get("pageNum");
        Integer pageSize = (Integer) params.get("pageSize");
        
        // 如果没有传分页参数，设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 5;
        }
        
        // 查询该用户的订单（分页）
        Map<String, Object> pageResult = orderService.listByUserIdPage(userId, pageNum, pageSize);
        
        result.setData(pageResult);
        result.success("获取订单列表成功");
        return result;
    }

    @ApiOperation(value = "订单管理接口")
    @PostMapping("/manage")
    public Result manage(@RequestBody Map<String, Object> params, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        String userId = (String) validateResult.getData();
        User user = userService.getById(userId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        // 获取分页参数
        Integer pageNum = (Integer) params.get("pageNum");
        Integer pageSize = (Integer) params.get("pageSize");
        
        // 如果没有传分页参数，设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 5;
        }
        
        Map<String, Object> pageResult;
        
        if (user.getType() == 1) {
            // 超级管理员：查看所有订单（分页）
            pageResult = orderService.listAllPage(pageNum, pageSize);
        } else if (user.getType() == 2) {
            // 信息管理员：查看自己店铺的所有订单（分页）
            QueryWrapper<Shop> shopQueryWrapper = new QueryWrapper<>();
            shopQueryWrapper.eq("user_id", userId);
            List<Shop> shops = shopService.list(shopQueryWrapper); // 查询该信息管理员负责的所有店铺
            
            // 如果没有店铺，返回空结果
            if (shops.isEmpty()) {
                pageResult = new HashMap<>();
                pageResult.put("records", new ArrayList<>());
                pageResult.put("total", 0);
                pageResult.put("size", pageSize);
                pageResult.put("current", pageNum);
                pageResult.put("pages", 0);
            } else {
                // 获取所有店铺ID
                List<String> shopIds = new ArrayList<>();
                for (Shop shop : shops) {
                    shopIds.add(shop.getId());
                }
                // 查询这些店铺的订单（分页）
                pageResult = orderService.listByShopIdsPage(shopIds, pageNum, pageSize);
            }
        } else {
            // 普通用户：无权限访问
            result.fail("只有管理员才能访问订单管理");
            return result;
        }
        
        result.setData(pageResult);
        result.success("获取订单管理列表成功");
        return result;
    }

    @ApiOperation(value = "根据ID查询订单")
    @PostMapping("/getById")
    public Result getById(@RequestBody Order order, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        String userId = (String) validateResult.getData();
        User user = userService.getById(userId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        Order orderData = orderService.getById(order.getId());
        if (orderData == null) {
            result.fail("订单不存在");
            return result;
        }
        
        if (user.getType() == 3 && !orderData.getUserId().equals(userId)) {
            result.fail("您只能查看自己的订单");
            return result;
        }
        
        result.setData(orderData);
        result.success("获取订单成功");
        return result;
    }

    @ApiOperation(value = "添加订单（结算）")
    @PostMapping("/add")
    public Result add(@RequestBody CheckoutVO checkoutVO, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        // 验证用户token
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        String userId = (String) validateResult.getData();
        User user = userService.getById(userId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        // 检查用户权限
        if (user.getType() == 1 || user.getType() == 2) {
            result.fail("管理员不能创建订单");
            return result;
        }
        
        // 验证订单项是否存在
        if (checkoutVO.getItems() == null || checkoutVO.getItems().isEmpty()) {
            result.fail("订单项不能为空");
            return result;
        }
        
        // 生成订单号的时间戳
        Date now = new Date();
        String timeStr = new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(now);
        
        // 按店铺分组商品
        List<Order> createdOrders = new ArrayList<>();
        List<String> shopCartIds = new ArrayList<>();
        
        Map<String, List<CheckoutItemVO>> shopItemsMap = new HashMap<>();
        
        for (CheckoutItemVO itemVO : checkoutVO.getItems()) {
            // 查询商品信息
            Goods goods = goodsService.getById(itemVO.getGoodsId());
            if (goods == null) {
                result.fail("商品不存在");
                return result;
            }
            
            // 按店铺ID分组
            String shopId = goods.getShopId();
            if (!shopItemsMap.containsKey(shopId)) {
                shopItemsMap.put(shopId, new ArrayList<CheckoutItemVO>());
            }
            shopItemsMap.get(shopId).add(itemVO);
            
            // 收集购物车项ID
            if (itemVO.getId() != null) {
                shopCartIds.add(itemVO.getId());
            }
        }
        
        // 遍历每个店铺，为每个店铺创建一个订单
        // 获取所有店铺ID的列表
        List<String> shopIds = new ArrayList<>(shopItemsMap.keySet());
        
        // 遍历每个店铺
        for (int i = 0; i < shopIds.size(); i++) {
            String shopId = shopIds.get(i);
            List<CheckoutItemVO> items = shopItemsMap.get(shopId);
            
            // 创建订单对象
            Order order = new Order();
            order.setId(IdUtil.simpleUUID());
            order.setUserId(userId);
            
            // 生成订单号：no + 时间戳 + 4位随机数 + 6位随机字符串
            String randomNum = String.format("%04d", (int)(Math.random() * 10000));
            String randomStr = IdUtil.simpleUUID().substring(0, 6);
            order.setNo("no" + timeStr + randomNum + randomStr);
            
            order.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(now));
            order.setStatus(0); // 0表示待支付
            
            // 计算订单总金额
            Double totalPrice = 0.0;
            List<OrderItem> orderItems = new ArrayList<>();
            
            for (CheckoutItemVO itemVO : items) {
                Goods goods = goodsService.getById(itemVO.getGoodsId());
                totalPrice += goods.getPrice() * itemVO.getNumber();
                
                OrderItem orderItem = new OrderItem();
                orderItem.setId(IdUtil.simpleUUID());
                orderItem.setOrderId(order.getId());
                orderItem.setGoodsId(itemVO.getGoodsId());
                orderItem.setNumber(itemVO.getNumber());
                orderItems.add(orderItem);
            }
            
            order.setTotalPrice(totalPrice);
            
            // 保存订单
            boolean orderSuccess = orderService.save(order);
            if (!orderSuccess) {
                result.fail("订单创建失败");
                return result;
            }
            
            // 保存订单项
            boolean itemsSuccess = orderItemService.saveBatch(orderItems);
            if (!itemsSuccess) {
                result.fail("订单项保存失败");
                return result;
            }
            
            createdOrders.add(order);
        }
        
        // 删除购物车中的商品
        if (!shopCartIds.isEmpty()) {
            shopCartService.deleteBatch(shopCartIds);
        }
        
        // 返回结果
        result.setData(createdOrders);
        result.success("订单创建成功");
        return result;
    }

    @ApiOperation(value = "删除订单")
    @PostMapping("/delete")
    public Result delete(@RequestBody Order order, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        String userId = (String) validateResult.getData();
        User user = userService.getById(userId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        Order orderData = orderService.getById(order.getId());
        if (orderData == null) {
            result.fail("订单不存在");
            return result;
        }
        
        if (user.getType() == 3 && !orderData.getUserId().equals(userId)) {
            result.fail("您只能删除自己的订单");
            return result;
        }
        
        boolean success = orderService.removeById(order.getId());
        if (success) {
            result.success("删除成功");
        } else {
            result.fail("删除失败");
        }
        
        return result;
    }
}
