package cn.granitech.aop.annotation;

import cn.granitech.business.plugins.expand.CrudAspectService;
import cn.granitech.web.enumration.SystemRightEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Author lg
 * @Date 2024-3-21
 * @Description: 切面指定抽象类注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CrudAspectAnnotation {


    /**
     * 系统权限枚举
     * @return
     */
    Class value();

}
