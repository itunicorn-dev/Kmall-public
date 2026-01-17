package com.xmut.backend.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要进行日志记录的方法
 */
@Target(ElementType.METHOD) // 定义注解的作用目标：这个注解只能用在方法上
@Retention(RetentionPolicy.RUNTIME) // 定义注解的保留策略（生命周期）：注解在运行时保留
@Documented // 生成JavaDoc文档时包含这个注解
public @interface OperLog {
    String operModule() default ""; // 表示操作的模块名称
    String operType() default ""; // 表示操作的HTTP方法类型
}
