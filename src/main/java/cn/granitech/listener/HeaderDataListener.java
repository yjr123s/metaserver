package cn.granitech.listener;

import cn.granitech.business.service.CrudService;
import cn.granitech.listener.event.HeaderDataEvent;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 头部数据处理的监听器
 */
@Component
public class HeaderDataListener implements ListenerInterface<HeaderDataEvent> {

    @Resource
    private CrudService crudService;


    @Override
    public void onApplicationEvent(HeaderDataEvent headerDataEvent) {
            try {
                //本月或本年
                Map<String, Object> currentMap = crudService.queryMapBySql(headerDataEvent.getCurrentSql());
                //上月或上年
                Map<String, Object> lastMap = crudService.queryMapBySql(headerDataEvent.getLastSql());
                //获取对应的key
                String key = headerDataEvent.getKey();
                Integer currentCount =  getCount(currentMap,key);
                Integer lastCount = getCount(lastMap,key);
                boolean requestIsIncrease = currentCount > lastCount;
                //获取绝对值
                Integer requestTrendValue=Math.abs(currentCount -lastCount);
                Map<String, Object> requestMap = new HashMap<>();
                requestMap.put("title", headerDataEvent.getTitle());
                requestMap.put("value", currentCount);//本月或本年数量
                requestMap.put("trendValue", requestTrendValue);//较去年或上月月
                requestMap.put("isIncrease", requestIsIncrease);//是否增长 b
                headerDataEvent.getProceed().add(headerDataEvent.getIndex(),requestMap);
            } catch (Exception e) {
                e.printStackTrace();
            }


    }


    //获取具体数量

    private Integer getCount(Map<String, Object> data,String key) {
        return ObjectUtil.isNotEmpty(data.get(key)) ? Integer.parseInt(data.get(key).toString()) : 0;
    }

}
