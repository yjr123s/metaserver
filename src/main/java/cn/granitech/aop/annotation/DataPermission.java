package cn.granitech.aop.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {
    /**
     * 指定权限字段在参数中的位置（从 0 开始）
     */
    int fieldParamIndex() default -1;
}