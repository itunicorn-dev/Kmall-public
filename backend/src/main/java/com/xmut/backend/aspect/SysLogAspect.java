package com.xmut.backend.aspect;

import com.xmut.backend.annotation.OperLog;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect // 标识这是一个切面类
@Slf4j
@Component
public class SysLogAspect {

    //定义一个切入点
    @Pointcut("@annotation(com.xmut.backend.annotation.OperLog)")
    public void pointcut(){
    }

    @Before("pointcut()") // 定义前置通知
    public void before(JoinPoint joinPoint){
        log.info("SysLogAspect before method executed"); // 输出日志：表示切面方法被执行了
        //2-方法签名，从中获取模块信息，方法名称，请求方式
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);
        log.info("Module: {}, Operation: {}", operLog.operModule(), operLog.operType());
    }

}
