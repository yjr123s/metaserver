package cn.granitech.aop;

import org.apache.commons.lang3.ObjectUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用于餐段周期的多转单锁的切面类
 */
@Component
@Aspect
public class MealCycleMultiToSingleAspect {
    @Pointcut(" execution(public * cn.granitech.web.controller.CrudController.saveRecord(..))")
    public void mealCycleMultiToSinglePointCut() {

    }

    @Around("mealCycleMultiToSinglePointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
      //获取方法参数
        Object[] args = joinPoint.getArgs();
        Map<String, Object> arg = (Map<String, Object>) args[2];

        if(ObjectUtils.isNotEmpty(arg) && arg.get("RecipeTemplateAdd")!=null){
            //说明匹配上注解上的参数了

            //获取参数
            //获取key为Recipe_template_detail的值
            List<Map<String, Object>> list =
                    (List<Map<String, Object>>) arg.get("Recipe_template_detail");
            //对其中multiple_dishes_type和multiple_week_day合并成多个dishes_type和week_day
            List<Map<String, Object>> newList=new ArrayList<>();
            list.stream().forEach(l->{
                List<Integer> multipleDishesType = (List<Integer>) l.get("multiple_dishes_type");
                List<Integer> multipleWeekDay = (List<Integer>) l.get("multiple_week_day");
                multipleDishesType.stream().forEach(dish->{
                    multipleWeekDay.stream().forEach(week->{
                        Map<String, Object> map = new HashMap<>();
                        map.put("dishes_type", dish);
                        map.put("week_day", week);
                        map.put("dish_select", l.get("dish_select"));
                        map.put("dishes_desc", l.get("dishes_desc"));
                        map.put("dishes_phoyo", l.get("dishes_phoyo"));
                        newList.add(map);
                    });
                });
            });

            list.clear();
            list.addAll(newList);

        }

        Object proceed = joinPoint.proceed(args);
        return proceed;

    }

}
