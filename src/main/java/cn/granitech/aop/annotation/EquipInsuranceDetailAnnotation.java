package cn.granitech.aop.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于扩展装备顶部数据的注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EquipInsuranceDetailAnnotation {
    //统计要删除数据的索引（就是我要在切面类的后置环绕通知中对不需要返回给前端的数据进行删除,能复用的数据就留着，不在原有的代码上进行修改符合ocp开闭原则）
    int[] value();
}
