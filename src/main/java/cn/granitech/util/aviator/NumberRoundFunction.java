package cn.granitech.util.aviator;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @description: 数字四舍五入方法
 * @author: liu gang
 * @create: 2022/10/14
 **/
public class NumberRoundFunction extends AbstractFunction {




    @Override
    public AviatorObject call(Map<String, Object> env,
                              AviatorObject arg1,
                              AviatorObject arg2) {
        double num = FunctionUtils.getNumberValue(arg1, env).doubleValue();
        int newScale = FunctionUtils.getNumberValue(arg2, env).intValue();
        return AviatorDouble.valueOf(new BigDecimal(num).setScale(newScale, BigDecimal.ROUND_HALF_UP).doubleValue());
    }

    public String getName() {
        return "number.round";
    }

}
