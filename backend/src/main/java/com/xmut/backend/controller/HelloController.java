package com.xmut.backend.controller;

import com.xmut.backend.entity.User;
import com.xmut.backend.utils.Result;
import org.springframework.web.bind.annotation.*;


/**
 * axios 联调测试接口
 */
@RestController
@RequestMapping("/kmall/hello")
public class HelloController {

    @GetMapping("/get")
    public Result get(@RequestParam(required = false) String type) {
        Result result = new Result();

        // 先返回 401，用来测试前端 statusCode 分支
        result.unauthorized("unauthorized");
        // 也可以切换成 success：
        // result.setData(type);
        // result.success("success");
        return result;
    }

    @PostMapping("/postTest")
    public Result postTest(@RequestParam String id) {
        Result result = new Result();

        result.setData(id);
        result.success();
        return result;
    }

    @PostMapping("/postJson")
    public Result postJson(@RequestBody User user) {
        Result result = new Result();

        result.setData(user == null ? null : user.getUsername());
        result.success();
        return result;
    }
}
