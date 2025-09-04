package cn.granitech.listener;

import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;

import java.util.concurrent.CountDownLatch;

/**
 * 监听器的公共接口
 */
public interface ListenerInterface<T extends ApplicationEvent> extends ApplicationListener<T> {


}
