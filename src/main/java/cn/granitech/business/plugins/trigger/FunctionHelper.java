package cn.granitech.business.plugins.trigger;

import cn.granitech.util.SpringHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/9/25 10:48
 * @Description: 触发器：回调函数注入工具类
 */
public class FunctionHelper {


    private static Map<String, FunctionLambda> functionMap = new HashMap<>();

    static {
        //回调函数注入 key将作为主键，请勿随意修改！！！！
        functionMap.put("打印日志", (paramMap) -> SpringHelper.getBean(FunctionService.class).callBackLog(paramMap));

    }

    public static void addFunction(String name,FunctionLambda function){
        functionMap.put(name,function);
    }

    public static Map<String, FunctionLambda> getFunctionMap() {
        return functionMap;
    }
}
