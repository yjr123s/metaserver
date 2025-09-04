package cn.granitech.business.plugins.trigger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author lg
 * @Date 2023/9/25 11:33
 * @Description: 方法回调service
 */
@Component
public class FunctionService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 函数回调示例
     *
     * @param paramMap
     */
    public void callBackLog(Map<String, Object> paramMap) {
        log.info("触发器：函数回调，参数：", paramMap);
    }


}
