package cn.granitech.aop.annotation;

import cn.granitech.web.enumration.SystemRightEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Author lg
 * @Date 2023/9/7 16:21
 * @Description: 系统权限拦截
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SystemRight {


    /**
     * 系统权限枚举
     * @return
     */
    SystemRightEnum value();

}
