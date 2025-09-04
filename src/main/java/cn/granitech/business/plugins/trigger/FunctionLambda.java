package cn.granitech.business.plugins.trigger;

import java.util.Map;

/**
 * @Author lg
 * @Date 2023/9/25 11:20
 * @Description: 函数式接口
 */
@FunctionalInterface
public interface FunctionLambda {

    public abstract void execute(Map<String, Object> paramMap);

}
