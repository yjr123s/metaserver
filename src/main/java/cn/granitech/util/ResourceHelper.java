package cn.granitech.util;

import cn.granitech.business.task.HeavyTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;

/**
 * 获取资源文件
 */
public class ResourceHelper {

    private static final Logger log = LoggerFactory.getLogger(ResourceHelper.class);

    private final static String RESOURCES_PATH = "classpath:";
    private final static String CONFIG_PATH = "file:./config/";


    /**
     * 获取配置文件
     *
     * @param location
     * @return
     */
    public static Resource[] getResources(String location) {
        Resource[] resources = {};
        try {
            //默认先从.config目录下获取配置文件
            resources = new PathMatchingResourcePatternResolver().getResources(
                    CONFIG_PATH + location);
        } catch (IOException e) {
            log.error("配置文件加载失败:{}。", location, e);
        }
        if (resources.length == 0) {
            try {
                resources = new PathMatchingResourcePatternResolver().getResources(
                        RESOURCES_PATH + location);
            } catch (IOException e) {
                log.error("配置文件加载失败:{}。", location, e);
            }
        }
        return resources;
    }

    /**
     * 获取配置文件
     *
     * @param location
     * @return
     */
    public static Resource getResource(String location) {
        //默认先从.config目录下获取配置文件
        Resource resource = new PathMatchingResourcePatternResolver().getResource(
                CONFIG_PATH + location);
        if (!resource.exists()) {
            resource = new PathMatchingResourcePatternResolver().getResource(
                    RESOURCES_PATH + location);
        }
        return resource;
    }


}
