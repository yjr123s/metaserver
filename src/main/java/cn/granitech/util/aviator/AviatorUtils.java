package cn.granitech.util.aviator;

import cn.granitech.util.RegexHelper;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.AviatorEvaluatorInstance;
import com.googlecode.aviator.Options;
import com.googlecode.aviator.exception.CompileExpressionErrorException;
import com.googlecode.aviator.exception.ExpressionSyntaxErrorException;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/8/11 11:25
 * @Description: 公式计算
 * https://www.yuque.com/boyan-avfmj/aviatorscript/cpow90
 */
public class AviatorUtils {

    private static final AviatorEvaluatorInstance AVIATOR = AviatorEvaluator.newInstance();

    static {
        //配置赋值
        AVIATOR.setOption(Options.ALWAYS_PARSE_FLOATING_POINT_NUMBER_INTO_DECIMAL, Boolean.TRUE);
        AVIATOR.setOption(Options.ENABLE_PROPERTY_SYNTAX_SUGAR, Boolean.FALSE);
        AVIATOR.setOption(Options.ALLOWED_CLASS_SET, Collections.emptySet());
        AVIATOR.setOption(Options.TRACE_EVAL, Boolean.FALSE);

        //函数注入
        try {
            AVIATOR.addStaticFunctions("StringUtils", StringUtils.class);
            AVIATOR.addStaticFunctions("DateUtil", DateUtil.class);
            AVIATOR.addStaticFunctions("NumberUtil", NumberUtil.class);
            AVIATOR.addStaticFunctions("Convert", Convert.class);
            AVIATOR.addStaticFunctions("StrUtil", StrUtil.class);
            AVIATOR.addStaticFunctions("ReflectUtil", ReflectUtil.class);

            AVIATOR.importFunctions(SystemUtils.class);
        } catch (Exception ignored) {
        }

        //自定义函数
        AVIATOR.addFunction(new AmountsFunction());
        AVIATOR.addFunction(new NumberRoundFunction());
        AVIATOR.addFunction(new getAutoIdFunction());
        AVIATOR.addFunction(new getIncrementIdFunction());
    }


    /**
     * 表达式计算
     *
     * @param expression
     * @param env
     * @return
     */
    public static Object eval(String expression, Map<String, Object> env) {
        expression = clearExpression(expression);
        return AVIATOR.execute(expression, env);
    }

    /**
     * 表达式计算
     *
     * @param expression
     * @return
     */
    public static Object eval(String expression) {
        return eval(expression, null);
    }

    /**
     * 语法验证
     *
     * @param expression
     * @return
     */
    public static String validate(String expression) {
        try {
            expression = clearExpression(expression);
            getInstance().validate(expression);
            return null;
        } catch (ExpressionSyntaxErrorException ex) {
            return ex.getMessage();
        } catch (CompileExpressionErrorException ex) {
            return ex.getMessage();
        }
    }

    private static String clearExpression(String expression){
        if(StringUtils.isBlank(expression)){
            return "";
        }
        return expression.replaceAll(RegexHelper.BRACE,"$1");
    }


    public static AviatorEvaluatorInstance getInstance() {
        return AVIATOR;
    }

}
