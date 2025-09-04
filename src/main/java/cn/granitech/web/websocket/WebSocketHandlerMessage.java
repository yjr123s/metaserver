package cn.granitech.web.websocket;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.websocket.constant.FunctionTypeConstant;
import cn.granitech.web.websocket.pojo.ClientVo;
import cn.granitech.web.websocket.pojo.ClothingCalculationData;
import com.alibaba.fastjson2.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

public class WebSocketHandlerMessage extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(WebSocketHandlerMessage.class);

    //使用Set存储每个用户的多个连接
    private static ConcurrentHashMap<String, Set<ClientVo>> userConnections = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        if (!CollectionUtils.isEmpty(attributes)) {
            String userId = (String) attributes.get("USER_ID");

            // 创建或获取该用户的连接集合
            Set<ClientVo> connections = userConnections.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>());

            // 添加新连接
            ClientVo newClient = new ClientVo(session, userId);
            connections.add(newClient);

            log.info("客户端连接,用户: {}, 当前连接数: {}, 总用户数: {}",
                    userId, connections.size(), userConnections.size());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        String userId = (String) attributes.get("USER_ID");

        if (userId != null && userConnections.containsKey(userId)) {
            Set<ClientVo> connections = userConnections.get(userId);

            // 移除当前关闭的连接
            connections.removeIf(client -> client.getSession().equals(session));

            // 如果该用户没有连接了，移除用户条目
            if (connections.isEmpty()) {
                userConnections.remove(userId);
            }

            log.info("连接关闭,用户: {}, 剩余连接数: {}, 总用户数: {}",
                    userId, connections.size(), userConnections.size());
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("接收到消息: {}", payload);
    }

    public static void sendMessage(String message, String userId) throws IOException {
        if (userConnections.containsKey(userId)) {
            Set<ClientVo> connections = userConnections.get(userId);

            // 向该用户的所有连接发送消息
            for (ClientVo client : connections) {
                WebSocketSession session = client.getSession();
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                }
            }
        }
    }

    /**
     * 获取当前所有在线用户的ID
     */
    public static Set<String> getOnlineUserIds() {
        return userConnections.keySet();
    }

    /**
     * 获取用户的所有连接
     */
    public static Set<ClientVo> getUserConnections(String userId) {
        return userConnections.getOrDefault(userId, Collections.emptySet());
    }

    /**
     * 被装计算发送计算进度
     * @param whetherItIsMultipleUnits
     * @param processed 已完成数
     * @param totalPersonnel 总数量
     * @param status 状态
     * @param requestId 消息唯一id
     * @param userId 用户id
     */
    public static void sendCalculationProgress(Integer processed, Integer totalPersonnel, Integer status, String requestId, ID userId,Boolean whetherItIsMultipleUnits) {
            try {
            //进度
            ClothingCalculationData calculationData = new ClothingCalculationData();
            calculationData.setWhetherItIsMultipleUnits(whetherItIsMultipleUnits);
            calculationData.setStatus(status);
            calculationData.setTotal(totalPersonnel);
            calculationData.setCompleted(processed);
            calculationData.setRequestId(requestId);
            calculationData.setFunctionType(FunctionTypeConstant.CLOTHING_CALCULATION);
            sendMessage(JSON.toJSONString(calculationData),userId.getId());
        }catch (Exception e){
            log.error("发送计算进度失败");
            e.printStackTrace();
        }
    }

}