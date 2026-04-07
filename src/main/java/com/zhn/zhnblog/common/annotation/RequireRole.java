package com.zhn.zhnblog.common.annotation;

import java.lang.annotation.*;

// 需要指定角色
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    String[] value(); // 允许的角色，如 {"ADMIN"} 或 {"ROLE_USER", "ADMIN"}
}
