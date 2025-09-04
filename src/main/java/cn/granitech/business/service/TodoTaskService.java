package cn.granitech.business.service;

import cn.granitech.business.timer.CronTaskRegistrar;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 待办任务
 *
 * @Author KanXiangGui
 * @Date 2023/11/16
 * @Description
 */
@Service
public class TodoTaskService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static final String CORN = "0 0 10 * * ?";

    private static final String REMIND_TYPE_KEY = "remindType";

    private static final String TODO_ITEM_KEY = "todoItem";

    private static final String RECORD_ID_KEY = "recordId";

    private static final String SUBJECT = "%s-我的待办任务";

    @Resource
    NotificationService notificationService;

    @Resource
    UserService userService;

    @Resource
    CronTaskRegistrar cronTaskRegistrar;

    /**
     * 发送提醒
     */
    public void sendTodoTaskReminders() {
        String today = DateUtil.today();
        List<EntityRecord> todoRecords = getTodoRecordsForToday(today);
        log.info("开始执行当天的待办消息推送={}", today);
        for (EntityRecord todoRecord : todoRecords) {
            sendRemindersForTodoRecord(todoRecord);
        }

    }

    /**
     * 查找当天的待办任务
     *
     * @return
     */
    private List<EntityRecord> getTodoRecordsForToday(String today) {
        String filter = String.format(" todoDate = '%s' ", today);
        return queryListRecord(SystemEntities.TodoTask, filter, null, null, null);
    }

    /**
     * 发送今天的待办任务提醒
     */
    private void sendRemindersForTodoRecord(EntityRecord todoRecord) {
        String message = todoRecord.getFieldValue(TODO_ITEM_KEY);
        String remindType = todoRecord.getFieldValue(REMIND_TYPE_KEY);
        ID recordId = todoRecord.getFieldValue(RECORD_ID_KEY);

        log.info("任务待办提醒记录ID={}", recordId);

        EntityRecord entityRecord = queryRecordById(recordId);
        if (entityRecord == null) {
            log.info("提醒记录不存在ID={}", recordId);
            return;
        }
        ID userId = entityRecord.getFieldValue(CommonFields.ownerUser);
        EntityRecord userRecord = userService.getUserById(userId);

        if (StrUtil.isNotBlank(remindType)) {
            List<String> notificationTypes = StrUtil.split(remindType, ",");
            for (String type : notificationTypes) {
                sendReminderBasedOnType(type, userRecord, message, recordId);
            }
        }
    }

    /**
     * 根据不同类型进行消息提醒
     */
    private void sendReminderBasedOnType(String type, EntityRecord userRecord, String message, ID recordId) {
        switch (type) {
            case "邮件":
                String email = userRecord.getFieldValue("email");
                if (StrUtil.isNotBlank(email)) {
                    notificationService.sendEmail(email, String.format(SUBJECT, DateUtil.today()), message);
                } else {
                    log.info("用户={}无邮件地址，发送提醒失败", userRecord.id());
                }
                break;
            case "短信":
                String mobilePhone = userRecord.getFieldValue("mobilePhone");
                if (StrUtil.isNotBlank(mobilePhone)) {
                    notificationService.sendSMS(mobilePhone, message);
                } else {
                    log.info("用户={}无手机号，发送提醒失败", userRecord.id());
                }
                break;
            case "通知":
                callerContext.setCallerId(SystemEntityCodes.ADMIN_USER_ID);
                notificationService.addNotification(userRecord.id(), recordId, NotificationTypeEnum.TODO_MSG, message);
                break;
            default:
                break;
        }
    }


    /**
     * 给定时执行的触发器(默认早上10点)
     */
    public void saveTodoTaskJob() {
        String corn = CORN;
        EntityRecord entityRecord = queryOneRecord(SystemEntities.SystemSetting, " settingName = 'todoTaskCorn' ", null, null);
        if (entityRecord != null) {
            corn = StrUtil.isNotBlank(entityRecord.getFieldValue(SystemService.SETTING_VALUE)) ?
                    entityRecord.getFieldValue(SystemService.SETTING_VALUE) : entityRecord.getFieldValue(SystemService.DEFAULT_VALUE);
        }
        cronTaskRegistrar.addCronTask(() -> sendTodoTaskReminders(), corn);
    }


}
