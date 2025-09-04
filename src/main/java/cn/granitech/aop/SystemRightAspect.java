package cn.granitech.aop;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.web.enumration.SystemRightEnum;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author lg
 * @Date 2023/9/7 16:23
 * @Description: 系统权限拦截
 */
@Aspect
@Component
public class SystemRightAspect {


    @Resource
    CallerContext callerContext;

    @Pointcut("@annotation(cn.granitech.aop.annotation.SystemRight)")
    public void check() {}



    @Before(value = "check()")
    public void digestCheck(JoinPoint joinPoint){
        SystemRight systemRight = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(SystemRight.class);
        if(!callerContext.checkSystemRight(systemRight.value())){
            throw new ServiceException("当前用户没有权限！");
        }
    }


}
