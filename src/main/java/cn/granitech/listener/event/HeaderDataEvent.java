package cn.granitech.listener.event;

import org.springframework.context.ApplicationEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * 获取头部数据的事件
 */
public class HeaderDataEvent  extends ApplicationEvent {

    private String key;
    //存储在proceed的索引位置
    private int index;
   // 用于计数等待
    private String currentSql;// 当前执行的sql
    private String lastSql;// 上月执行的sql
    private String title;// 标题
    private List<Map<String, Object>> proceed;// 处理后的数据
    public HeaderDataEvent(Object source,String key,int index, String currentSql, String lastSql, String title,List<Map<String, Object>> proceed) {
        super(source);
        this.currentSql = currentSql;
        this.lastSql = lastSql;
        this.proceed = proceed;
        this.index = index;
        this.key = key;
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getCurrentSql() {
        return currentSql;
    }

    public int getIndex() {
        return index;
    }

    public String getLastSql() {
        return lastSql;
    }

    public List<Map<String, Object>> getProceed() {
        return proceed;
    }

    public String getKey() {
        return key;
    }
}
