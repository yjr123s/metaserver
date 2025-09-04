package cn.granitech.web.websocket;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.RoleService;
import cn.granitech.business.service.UserService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.person.PersonHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ReferenceList;
import cn.granitech.web.websocket.constant.FunctionTypeConstant;
import cn.granitech.web.websocket.pojo.UserAlertData;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.socket.TextMessage;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预警业务处理类
 */
@Component
public class EarlyWarningBusinessProcessing {
    @Resource
    private CrudService crudService;
    private final Logger log = LoggerFactory.getLogger(getClass());
    @Scheduled(cron="0/10 * *  * * ? ")   //每10秒执行一次
    public void sendSortedAlertsToUsers() {
        Map<String, UserAlertData> stringUserAlertDataMap = groupAlertsByUser();
        if (CollectionUtils.isEmpty(stringUserAlertDataMap)) {
            log.info("没有需要发送的消息");
            return;
        }
        stringUserAlertDataMap.forEach((userId, alertData) -> {
            try {
                // 对预警信息按警告级别进行排序
                List<Map<String, Object>> warnings = Optional.ofNullable(alertData.getWarnings())
                        .orElse(new ArrayList<>());
                List<Map<String, Object>> newSortWarnings = warnings.stream()
                        .filter(map -> map.containsKey("c_warning_level") && map.get("c_warning_level") instanceof Number)
                        .sorted(Comparator.comparingLong(map ->
                                ((Number) map.get("c_warning_level")).longValue()))
                        .collect(Collectors.toList());
                alertData.setWarnings(newSortWarnings);
                alertData.setFunctionType(FunctionTypeConstant.WARNING);
                alertData.setRequestId(UUID.randomUUID().toString());
                // 使用WebSocket发送消息给指定用户
                WebSocketHandlerMessage.sendMessage(JSON.toJSONString(alertData), userId);
            } catch (IOException e) {
                log.error("向用户 {} 发送消息失败: {}", userId, e.getMessage(), e);
            }
        });
    }
    /**
     * 获取当前用户预警
     */
    public Map<String, UserAlertData> groupAlertsByUser() {
        Set<String> onlineUserIds = WebSocketHandlerMessage.getOnlineUserIds();
        if (onlineUserIds.isEmpty()) {
            log.info("没有在线用户，跳过查询");
            return Collections.emptyMap();
        }

        String inClause = onlineUserIds.stream()
                .map(id -> "'" + id + "'")
                .collect(Collectors.joining(", "));

        // 查询两种类型的消息
        List<Map<String, Object>> warnings = crudService.queryListBySql(queryEarlyWarning(inClause));
        List<Map<String, Object>> notices = crudService.queryListBySql(queryImportantNotification(inClause));

        // 按用户分组
        Map<String, UserAlertData> userAlertMap = new HashMap<>();

        // 初始化每个用户
        for (String userId : onlineUserIds) {
            userAlertMap.put(userId, new UserAlertData());
        }

        // 处理预警消息
        for (Map<String, Object> warning : warnings) {
            String userId = String.valueOf(warning.get("touser"));
            UserAlertData data = userAlertMap.get(userId);
            if (data != null) {
                data.getWarnings().add(warning);
            }
        }

        // 处理通知消息
        for (Map<String, Object> notice : notices) {
            String userId = String.valueOf( notice.get("c_user_id"));
            UserAlertData data = userAlertMap.get(userId);
            if (data != null) {
                data.getNotices().add(notice);
            }
        }

        return userAlertMap;
    }
    //查询预警信息sql
    private String queryEarlyWarning(String toUsers){
        return String.format("select notification.*,unit.c_unit_name from t_notification as notification \n" +
                "LEFT JOIN t_unit as unit\n" +
                "ON unit.unitid=notification.c_unit and unit.isdeleted=0\n" +
                " WHERE notification.isdeleted=0  and \n" +
                " notification.toUser IN(%s) \n" +
                "AND notification.c_whether_to_process= 0 and notification.unread=1 \n" +
                "ORDER BY notification.createdOn , notification.toUser DESC",toUsers);
    }
    //查询重要通知信息sql
    private String queryImportantNotification(String toUsers){
        return String.format("select * from t_salary_notice as notice \n" +
                "inner join t_salary_notice_info as info\n" +
                "on info.mdsalary_noticeid=notice.salary_noticeid and info.isdeleted=0\n" +
                "where notice.isdeleted=0 and info.c_user_id in (%s) and notice.c_notice_type=4\n" +
                "and info.c_status=1 order by notice.createdOn",toUsers);
    }



}
