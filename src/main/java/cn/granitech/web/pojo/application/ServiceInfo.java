package cn.granitech.web.pojo.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author lg
 * @Date 2023/11/3 17:07
 * @Description: 配置文件中 server下的配置
 */
@Component
@ConfigurationProperties(prefix = "server")
public class ServiceInfo {

    private int port;


    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
