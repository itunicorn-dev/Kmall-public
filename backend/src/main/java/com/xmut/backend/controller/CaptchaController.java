package com.xmut.backend.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import cn.hutool.core.util.IdUtil;
import com.xmut.backend.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 验证码控制器
 */
@RestController
@RequestMapping("/kmall/captcha")
@Api(tags = "CaptchaController :验证码控制器")
public class CaptchaController {

    @Autowired
    private RedisTemplate redisTemplate;

    @ApiOperation(value = "生成验证码")
    @GetMapping("/generate")
    public Result generate() {
        // 宽、高、字符数、干扰线数
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(100, 40, 4, 0);
        // 4位数字
        lineCaptcha.setGenerator(new RandomGenerator("0123456789", 4));

        // 生成一个captchaId（UUID），前端登录时带回来
        String captchaId = IdUtil.simpleUUID();

        String captchaCode = lineCaptcha.getCode();
        String redisKey = "captcha:" + captchaId;
        // 5分钟过期
        redisTemplate.opsForValue().set(redisKey, captchaCode, 5, TimeUnit.MINUTES);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        // 把图片写到内存里
        lineCaptcha.write(outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        String base64Image = Base64.getEncoder().encodeToString(imageBytes); // 编码成字符串
        // 这里直接按png返回
        String dataUrl = "data:image/png;base64," + base64Image;

        Map<String, Object> data = new HashMap<>();
        data.put("captchaId", captchaId);
        data.put("img", dataUrl);

        Result result = new Result();
        result.success("生成成功");
        result.setData(data);
        return result;
    }
}
