package cn.granitech.aop.annotation;

import java.lang.annotation.*;

/**
 * 接口限流
 * @author KanXiangGui
 */
@Inherited
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface VisitLimit {

    //标识 指定sec时间段内的访问次数限制
    int limit() default 5;

    //标识 时间段（秒）
    long sec() default 2;

}
