package cn.granitech.util.aviator;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.RedisKeyEnum;
import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorLong;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Map;

/**
 * @description: 获取自增Id
 * @author: liu gang
 * @create: 2024-3-29
 **/
public class getIncrementIdFunction extends AbstractFunction {


    @Override
    public AviatorObject call(Map<String, Object> env,
                              AviatorObject arg1) {
        String key = FunctionUtils.getStringValue(arg1, env);

        RedisUtil redisUtil = SpringHelper.getBean(RedisUtil.class);
        Long increment = redisUtil.increment(RedisKeyEnum.INCREMENT_ID.getKey(key));
        return AviatorLong.valueOf(increment);
    }

    public String getName() {
        return "getIncrementId";
    }

}
