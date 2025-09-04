package cn.granitech.aop;

import cn.granitech.aop.annotation.CrudAspectAnnotation;
import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.plugins.expand.CrudAspectService;
import cn.granitech.business.plugins.expand.SaveAspectService;
import cn.granitech.exception.ResponseBeanException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description:
 * @Author: lg
 * @Date: 2024-3-20
 * @Version: 1.0
 */

@Component
@Aspect
public class CrudAspect {

    private final Logger log = LoggerFactory.getLogger(getClass());

    CrudAspectService crudAspectService;

    Map<Class, CrudAspectService> aspectServiceMap = new HashMap<>();

    /**
     * 注册CrudAspectService
     *
     * @param crudAspectService
     */
    public void registerCrudAspectService(CrudAspectService crudAspectService) {
        Class<?> superclass = crudAspectService.getClass().getSuperclass();
        if (superclass == null) {
            this.crudAspectService = crudAspectService;
        } else {
            aspectServiceMap.put(superclass, crudAspectService);
        }
    }

    /**
     * 定义一个切入点.
     * 解释下：
     * <p>
     * ~ 第一个 * 代表任意修饰符及任意返回值.
     * ~ 第二个 * 定义在web包或者子包
     * ~ 第三个 * 任意方法
     * ~ .. 匹配任意数量的参数.
     */
    @Pointcut("execution( public * cn.granitech.business.service.CrudService.*(..)) " +
            "|| execution( public * cn.granitech.business.service.ShareAccessService.*(..))")
    public void aopPointCut() {
    }

    @Before("aopPointCut()")
    public void doBefore(JoinPoint joinPoint) {
        CrudAspectService aspectService = getCrudAspectService(joinPoint);
        if (aspectService != null) {
            aspectService.doBefore(joinPoint.getSignature().getName(), joinPoint.getArgs());
            Object obj = aspectService.doBeforeAndBreak(joinPoint.getSignature().getName(), joinPoint.getArgs());
            if (obj != null) {
                throw new ResponseBeanException(obj);
            }
        }
    }


    @After("aopPointCut()")
    public void doAfter(JoinPoint joinPoint) {
        CrudAspectService aspectService = getCrudAspectService(joinPoint);
        if (aspectService != null) {
            aspectService.doAfter(joinPoint.getSignature().getName(), joinPoint.getArgs());
        }
    }

    @Around("aopPointCut()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        CrudAspectService aspectService = getCrudAspectService(joinPoint);
        if (aspectService != null) {
            Object proceed = joinPoint.proceed();
            Object obj = aspectService.doAround(joinPoint.getSignature().getName(), joinPoint.getArgs(), proceed);
            return obj != null ? obj : proceed;
        }
        return joinPoint.proceed();
    }

    private CrudAspectService getCrudAspectService(JoinPoint joinPoint) {
        CrudAspectAnnotation crudAspectAnnotation = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(CrudAspectAnnotation.class);
        if (crudAspectAnnotation != null) {
            Class aClass = crudAspectAnnotation.value();
            if (aspectServiceMap.get(aClass) != null) {
                return aspectServiceMap.get(aClass);
            }
        }
        return crudAspectService;
    }

}
