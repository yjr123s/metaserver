package cn.granitech.util.aviator;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.SpringHelper;
import com.googlecode.aviator.annotation.Import;
import com.googlecode.aviator.annotation.ImportScope;

import java.util.Date;

/**
 * @Author lg
 * @Date 2023/8/15 10:12
 * @Description: 系统数据获取工具类（提供给Aviator使用）
 */
@Import(ns = "system", scopes = {ImportScope.Static})
public class SystemUtils {


    private static CallerContext callerContext = SpringHelper.getBean(CallerContext.class);


    public static String callerId() {
        return callerContext.getCallerId();
    }

    public static String departmentId() {
        return callerContext.getDepartmentId();
    }

    public static Date now() {
        return new Date();
    }


}
