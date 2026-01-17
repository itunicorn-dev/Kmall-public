package com.xmut.backend.controller;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xmut.backend.entity.Goods;
import com.xmut.backend.entity.Shop;
import com.xmut.backend.entity.User;
import com.xmut.backend.service.GoodsService;
import com.xmut.backend.service.ShopService;
import com.xmut.backend.service.UserService;
import com.xmut.backend.utils.JwtUtil;
import com.xmut.backend.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @ClassName GoodsController
 * @Description: 商品控制器
 */
@RestController
@RequestMapping("/kmall/goods/public")
@Api(tags = "GoodsController :商品控制器")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private UserService userService;

    @Autowired
    private ShopService shopService;

    @ApiOperation(value = "查询商品列表（支持关键词搜索）")
    @ApiImplicitParam(name = "keyword", value = "商品名称关键词", required = false, dataType = "String", paramType = "query")
    @PostMapping("/list")
    public Result list(String keyword) {
        Result result = new Result();
        List<Goods> list = goodsService.list(keyword);
        result.setData(list);
        result.success("获取list成功");
        return result;
    }

    @ApiOperation(value = "添加商品")
    @PostMapping("/add")
    public Result add(@RequestBody Goods goods, @RequestHeader(value = "token", required = false) String token) {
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
        
        if (user.getType() == 1) {
            result.fail("超级管理员不能添加商品");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限添加商品");
            return result;
        }
        
        if (user.getType() == 2) {
            QueryWrapper<Shop> shopWrapper = new QueryWrapper<>();
            shopWrapper.eq("user_id", userId);
            List<Shop> shopList = shopService.list(shopWrapper);
            
            if (shopList == null || shopList.isEmpty()) {
                result.fail("您还没有创建商店");
                return result;
            }
            
            boolean isUserShop = false;
            for (Shop shop : shopList) {
                if (shop.getId().equals(goods.getShopId())) {
                    isUserShop = true;
                    break;
                }
            }
            
            if (!isUserShop) {
                result.fail("您只能向自己的商店添加商品");
                return result;
            }
        }
        
        goods.setId(IdUtil.simpleUUID());
        
        Date now = new Date();
        goods.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(now));
        
        boolean success = goodsService.save(goods);
        if (success) {
            result.success("添加成功");
        } else {
            result.fail("添加失败");
        }
        
        return result;
    }

    @ApiOperation(value = "更新商品")
    @PostMapping("/update")
    public Result update(@RequestBody Goods goods, @RequestHeader(value = "token", required = false) String token) {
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
        
        if (user.getType() == 1) {
            result.fail("超级管理员不能修改商品");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限修改商品");
            return result;
        }
        
        if (user.getType() == 2) {
            QueryWrapper<Shop> shopWrapper = new QueryWrapper<>();
            shopWrapper.eq("user_id", userId);
            List<Shop> shopList = shopService.list(shopWrapper);
            
            if (shopList == null || shopList.isEmpty()) {
                result.fail("您还没有创建商店");
                return result;
            }
            
            boolean isUserShop = false;
            for (Shop shop : shopList) {
                if (shop.getId().equals(goods.getShopId())) {
                    isUserShop = true;
                    break;
                }
            }
            
            if (!isUserShop) {
                result.fail("您只能修改自己商店的商品");
                return result;
            }
        }
        
        boolean success = goodsService.updateById(goods);
        if (success) {
            result.success("更新成功");
        } else {
            result.fail("更新失败");
        }
        
        return result;
    }

    @ApiOperation(value = "删除商品")
    @PostMapping("/delete/{id}")
    public Result delete(@PathVariable String id, @RequestHeader(value = "token", required = false) String token) {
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
        
        Goods goods = goodsService.getById(id);
        if (goods == null) {
            result.fail("商品不存在");
            return result;
        }
        
        if (user.getType() == 1) {
            result.fail("超级管理员不能删除商品");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限删除商品");
            return result;
        }
        
        if (user.getType() == 2) {
            QueryWrapper<Shop> shopWrapper = new QueryWrapper<>();
            shopWrapper.eq("user_id", userId);
            List<Shop> shopList = shopService.list(shopWrapper);
            
            if (shopList == null || shopList.isEmpty()) {
                result.fail("您还没有创建商店");
                return result;
            }
            
            boolean isUserShop = false;
            for (Shop shop : shopList) {
                if (shop.getId().equals(goods.getShopId())) {
                    isUserShop = true;
                    break;
                }
            }
            
            if (!isUserShop) {
                result.fail("您只能删除自己商店的商品");
                return result;
            }
        }
        
        boolean success = goodsService.removeById(id);
        if (success) {
            result.success("删除成功");
        } else {
            result.fail("删除失败");
        }
        
        return result;
    }

    @ApiOperation(value = "根据ID查询商品")
    @GetMapping("/getById/{id}")
    public Result getById(@PathVariable String id) {
        Result result = new Result();
        
        Goods goods = goodsService.getById(id);
        if (goods != null) {
            result.success("查询成功");
            result.setData(goods);
        } else {
            result.fail("商品不存在");
        }
        
        return result;
    }

    @ApiOperation(value = "根据商店ID查询商品")
    @GetMapping("/getByShopId/{shopId}")
    public Result getByShopId(@PathVariable String shopId) {
        Result result = new Result();
        
        List<Goods> list = goodsService.listByShopId(shopId);
        result.success("查询成功");
        result.setData(list);
        
        return result;
    }
}
