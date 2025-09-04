package cn.granitech.autoconfig;

import cn.granitech.util.ResourceHelper;
import com.alibaba.fastjson2.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * 国际化
 */
@Component
public class JsonMessageSource {


    private final Logger log = LoggerFactory.getLogger(getClass());

    private Map<Locale, Map<String, String>> messagesByLocale = new HashMap<>();

    private Map<String, Object> configMap = new HashMap<>();

    private final String JSON_PATH = "i18n/message.*.json";
    private final String CONFIG_PATH =  "i18n/message.json";


    public JsonMessageSource(){
        initMessage();
    }

    public void initMessage(){
        messagesByLocale = new HashMap<>();

        Resource config = ResourceHelper.getResource(CONFIG_PATH);
        try {
            configMap = JSON.parseObject(config.getInputStream(), HashMap.class);
        } catch (IOException e) {
            log.error("加载国际化目录失败！",e);
        }

        Resource[] resources = ResourceHelper.getResources(JSON_PATH);
        if (resources.length == 0) {
            log.info("未加载到国际化文件。");
            return;
        }
        for (Resource resource : resources) {
            String locale = Objects.requireNonNull(resource.getFilename()).split("\\.")[1];
            try {
                Map<String, String> messagesMap = JSON.parseObject(resource.getInputStream(), HashMap.class);
                messagesByLocale.put(new Locale(locale), messagesMap);
            } catch (IOException ex) {
                log.error("{}加载到国际化文件失败！", locale, ex);
            }
            log.info("加载到国际化文件：{}", locale);
        }
    }

    public String getMessage(String message, Locale locale) {
        if (!messagesByLocale.containsKey(locale)) {
            return message;
        }
        return messagesByLocale.get(locale).getOrDefault(message, message);
    }

    public Map<String, Object> getConfigMap() {
        return configMap;
    }
}
