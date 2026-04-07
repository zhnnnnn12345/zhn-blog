package com.zhn.zhnblog.common.annotation;


import java.lang.annotation.*;

// 需要登陆
@Target(ElementType.METHOD)          // 只能用在方法上
@Retention(RetentionPolicy.RUNTIME)  // 运行时保留，供 AOP 读取
@Documented                          // 生成 Javadoc 时包含该注解信息
public @interface RequireLogin {
}
