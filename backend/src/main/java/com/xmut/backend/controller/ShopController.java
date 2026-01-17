package com.xmut.backend.controller;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xmut.backend.entity.Shop;
import com.xmut.backend.entity.User;
import com.xmut.backend.service.ShopService;
import com.xmut.backend.service.UserService;
import com.xmut.backend.utils.JwtUtil;
import com.xmut.backend.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 商店控制器
 */
@RestController
@RequestMapping("/kmall/shop")
@Api(tags = "ShopController :商店控制器")
public class ShopController {

    @Autowired
    private ShopService shopService;

    @Autowired
    private UserService userService;

    @PostMapping("/add")
    @ApiOperation(value = "添加商店")
    public Result add(@RequestBody Shop shop, @RequestHeader(value = "token", required = false) String token) {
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
            result.fail("超级管理员不能添加商店");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限添加商店");
            return result;
        }
        
        shop.setId(IdUtil.simpleUUID());
        shop.setUserId(userId);
        
        Date now = new Date();
        shop.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(now));
        
        boolean success = shopService.save(shop);
        if (success) {
            result.success("添加成功");
        } else {
            result.fail("添加失败");
        }
        return result;
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改商店")
    public Result update(@RequestBody Shop shop, @RequestHeader(value = "token", required = false) String token) {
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
            result.fail("超级管理员不能修改商店");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限修改商店");
            return result;
        }
        
        Shop existShop = shopService.getById(shop.getId());
        if (existShop == null) {
            result.fail("商店不存在");
            return result;
        }
        
        if (!existShop.getUserId().equals(userId)) {
            result.fail("您只能修改自己的商店");
            return result;
        }
        
        boolean success = shopService.updateById(shop);
        if (success) {
            result.success("修改成功");
        } else {
            result.fail("修改失败");
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    @ApiOperation(value = "删除商店")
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
        
        if (user.getType() == 1) {
            result.fail("超级管理员不能删除商店");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限删除商店");
            return result;
        }
        
        Shop existShop = shopService.getById(id);
        if (existShop == null) {
            result.fail("商店不存在");
            return result;
        }
        
        if (!existShop.getUserId().equals(userId)) {
            result.fail("您只能删除自己的商店");
            return result;
        }
        
        boolean success = shopService.removeById(id);
        if (success) {
            result.success("删除成功");
        } else {
            result.fail("删除失败");
        }
        return result;
    }

    @GetMapping("/list")
    @ApiOperation(value = "查询所有商店")
    public Result list(@RequestHeader(value = "token", required = false) String token) {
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
        
        List<Shop> list;
        
        if (user.getType() == 1) {
            list = shopService.list();
        } else if (user.getType() == 2) {
            QueryWrapper<Shop> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId);
            list = shopService.list(wrapper);
        } else {
            result.fail("前端用户没有权限查看商店");
            return result;
        }
        
        for (Shop shop : list) { // 遍历查询到的所有商店
            User shopUser = userService.getById(shop.getUserId()); // 通过商店的userId查询对应的用户信息
            if (shopUser != null) {
                shop.setUsername(shopUser.getUsername()); // 把用户名设置到shop对象的username字段中
            }
        }
        
        result.success("查询成功");
        result.setData(list);
        return result;
    }

    @GetMapping("/getById/{id}")
    @ApiOperation(value = "根据ID查询商店")
    public Result getById(@PathVariable String id, @RequestHeader(value = "token", required = false) String token) {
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
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限查看商店");
            return result;
        }
        
        Shop shop = shopService.getById(id);
        if (shop != null) {
            result.success("查询成功");
            result.setData(shop);
        } else {
            result.fail("商店不存在");
        }
        return result;
    }

    @GetMapping("/getByUserId/{userId}")
    @ApiOperation(value = "根据用户ID查询商店")
    public Result getByUserId(@PathVariable String userId, @RequestHeader(value = "token", required = false) String token) {
        Result result = new Result();
        
        Result validateResult = JwtUtil.validateToken(token);
        if (!validateResult.getStatusCode().equals("200")) {
            result.fail("未登录或token无效");
            return result;
        }
        
        String currentUserId = (String) validateResult.getData();
        User user = userService.getById(currentUserId);
        
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        
        if (user.getType() == 3) {
            result.fail("前端用户没有权限查看商店");
            return result;
        }
        
        QueryWrapper<Shop> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<Shop> list = shopService.list(wrapper);
        result.success("查询成功");
        result.setData(list);
        return result;
    }

    @GetMapping("/search/{keyword}")
    @ApiOperation(value = "搜索商店")
    public Result search(@PathVariable String keyword) {
        Result result = new Result();
        
        // 构建查询条件
        QueryWrapper<Shop> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("shopname", keyword.trim());
        }
        
        // 查询所有商店
        List<Shop> list = shopService.list(wrapper);
        
        // 为每个商店添加管理员用户名
        for (Shop shop : list) {
            User shopUser = userService.getById(shop.getUserId());
            if (shopUser != null) {
                shop.setUsername(shopUser.getUsername());
            }
        }
        
        result.success("搜索成功");
        result.setData(list);
        return result;
    }
}
