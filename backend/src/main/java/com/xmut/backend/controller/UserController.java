package com.xmut.backend.controller;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.core.util.IdUtil;
import com.xmut.backend.annotation.OperLog;
import com.xmut.backend.entity.User;
import com.xmut.backend.service.UserService;
import com.xmut.backend.utils.JwtUtil;
import com.xmut.backend.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/kmall/user")
@Api(tags = "UserController :用户控制器")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate redisTemplate;

    @PostMapping("/login")
    @ApiOperation(value = "用户登录")
    public Result login(@RequestBody User user) {
        Result result = new Result();

        // 获取用户输入的验证码 + captchaId
        String inputCaptcha = user.getCaptcha();
        String captchaId = user.getCaptchaId();

        // 检查验证码是否为空
        if (inputCaptcha == null || inputCaptcha.trim().isEmpty()) {
            result.fail("请输入验证码");
            return result;
        }
        if (captchaId == null || captchaId.trim().isEmpty()) {
            result.fail("验证码已过期，请刷新");
            return result;
        }

        // 用captchaId从Redis获取验证码（不再依赖session）
        String redisKey = "captcha:" + captchaId.trim();
        String redisCaptcha = (String) redisTemplate.opsForValue().get(redisKey);

        // 检查验证码是否过期
        if (redisCaptcha == null) {
            result.fail("验证码已过期，请刷新");
            return result;
        }

        // 比对验证码
        if (!redisCaptcha.equalsIgnoreCase(inputCaptcha.trim())) {
            result.fail("验证码错误");
            return result;
        }

        // 删除Redis中的验证码
        redisTemplate.delete(redisKey);


        User userExit = userService.getByUsername(user.getUsername());

        if (userExit == null) {
            result.fail("用户不存在");
            return result;
        }
        
        // 检查用户是否被禁用
        if (userExit.getUseful() == null || userExit.getUseful() == 0) {
            result.fail("用户已被禁用");
            return result;
        }
        
        String password = user.getPassword() + userExit.getSalt();
        String md5Password = DigestUtil.md5Hex(password);

        if (!userExit.getPassword().equals(md5Password)) {
            result.fail("密码错误");
        } else {
                String token = JwtUtil.generateTokenByTime(userExit.getId());
                result.setMessage("登录成功");
                
                // 返回token和用户信息
                Map<String, Object> loginData = new HashMap<>();
                loginData.put("token", token);
                loginData.put("userId", userExit.getId());
                loginData.put("username", userExit.getUsername());
                loginData.put("type", userExit.getType());
                result.setData(loginData);

                // 将userId和token放入redis
                redisTemplate.opsForValue().set(userExit.getId(), token);
            }

        return result;
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加用户")
    @OperLog(operModule = "用户管理", operType = "POST")
    public Result add(@Valid @RequestBody User user, BindingResult bindingResult) {
        Result result = new Result();

        // 参数校验
        if (bindingResult.hasErrors()) { // 检查是否有校验错误
            String errorMessage = bindingResult.getFieldError().getDefaultMessage();
            result.fail(errorMessage);
            return result;
        }

        // 检查用户名是否已存在
        User existUser = userService.getByUsername(user.getUsername());
        if (existUser != null) {
            result.fail("用户名已存在");
            return result;
        }

        // 生成ID和盐值
        user.setId(IdUtil.simpleUUID());
        user.setSalt(IdUtil.simpleUUID());

        // 密码加密
        String password = user.getPassword() + user.getSalt();
        String md5Password = DigestUtil.md5Hex(password);
        user.setPassword(md5Password);

        // 设置创建时间
        Date now = new Date();
        user.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(now));

        // 默认可用
        if (user.getUseful() == null) {
            user.setUseful(1);
        }

        boolean success = userService.save(user);
        if (success) {
            result.success("添加成功");
        } else {
            result.fail("添加失败");
        }

        return result;
    }
    
    @PostMapping("/update")
    @ApiOperation(value = "修改用户")
    @OperLog(operModule = "用户管理", operType = "POST")
    public Result update(@Valid @RequestBody User user, BindingResult bindingResult) {
        Result result = new Result();

        // 参数校验
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError().getDefaultMessage();
            result.fail(errorMessage);
            return result;
        }

        boolean success = userService.updateById(user);
        if (success) {
            result.success("修改成功");
        } else {
            result.fail("修改失败");
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    @ApiOperation(value = "删除用户")
    @OperLog(operModule = "用户管理", operType = "DELETE")
    public Result delete(@PathVariable String id) {
        Result result = new Result();
        boolean success = userService.removeById(id);
        if (success) {
            result.success("删除成功");
        } else {
            result.fail("删除失败");
        }
        return result;
    }

    @PostMapping("/enable/{id}")
    @ApiOperation(value = "启用用户")
    @OperLog(operModule = "用户管理", operType = "POST")
    public Result enable(@PathVariable String id) {
        Result result = new Result();
        User user = userService.getById(id);
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        user.setUseful(1);
        boolean success = userService.updateById(user);
        if (success) {
            result.success("启用成功");
        } else {
            result.fail("启用失败");
        }
        return result;
    }

    @PostMapping("/disable/{id}")
    @ApiOperation(value = "禁用用户")
    @OperLog(operModule = "用户管理", operType = "POST")
    public Result disable(@PathVariable String id) {
        Result result = new Result();
        User user = userService.getById(id);
        if (user == null) {
            result.fail("用户不存在");
            return result;
        }
        user.setUseful(0);
        boolean success = userService.updateById(user);
        if (success) {
            result.success("禁用成功");
        } else {
            result.fail("禁用失败");
        }
        return result;
    }

    @PostMapping("/resetPassword")
    @ApiOperation(value = "重置密码")
    @OperLog(operModule = "用户管理", operType = "POST")
    public Result resetPassword(@RequestBody User user) {
        Result result = new Result();

        User existUser = userService.getById(user.getId());
        if (existUser == null) {
            result.fail("用户不存在");
            return result;
        }

        // 重新生成盐值
        String newSalt = IdUtil.simpleUUID();
        existUser.setSalt(newSalt);

        // 使用新的盐值进行密码加密
        String password = user.getPassword() + newSalt;
        String md5Password = DigestUtil.md5Hex(password);
        existUser.setPassword(md5Password);

        boolean success = userService.updateById(existUser);
        if (success) {
            result.success("重置密码成功");
        } else {
            result.fail("重置密码失败");
        }

        return result;
    }

    @GetMapping("/list")
    @ApiOperation(value = "查询所有用户")
    public Result list() {
        Result result = new Result();
        List<User> list = userService.list();
        result.success("查询成功");
        result.setData(list);
        return result;
    }

    @GetMapping("/listByType/{type}")
    @ApiOperation(value = "按类型查询用户")
    public Result listByType(@PathVariable Integer type) {
        Result result = new Result();
        List<User> list = userService.getByType(type);
        result.success("查询成功");
        result.setData(list);
        return result;
    }

    @GetMapping("/getById/{id}")
    @ApiOperation(value = "根据ID查询用户")
    public Result getById(@PathVariable String id) {
        Result result = new Result();
        User user = userService.getById(id);
        if (user != null) {
            result.success("查询成功");
            result.setData(user);
        } else {
            result.fail("用户不存在");
        }
        return result;
    }
}
