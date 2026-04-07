package com.zhn.zhnblog.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckOwnership {
    // 资源类型，用于确定从哪个Service获取拥有者ID
    String resourceType(); // 如 "article", "comment"
    // 资源ID在方法参数中的索引（从0开始）
    int resourceIdIndex();
}