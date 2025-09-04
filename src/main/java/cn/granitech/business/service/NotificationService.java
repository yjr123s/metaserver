package cn.granitech.business.service;

import cn.granitech.integration.dingtalk.DingTalkSdk;
import cn.granitech.integration.wxwork.WxWorkSdk;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.cache.QueryCache;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.pojo.application.*;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/20 9:53
 * @Description: 消息通知
 */
@Service
public class NotificationService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    CallerContext callerContext;

    @Resource
    RedisUtil redisUtil;

    @Resource
    SystemSetting systemSetting;

    @Resource
    UserService userService;


    /**
     * 新增消息通知
     *
     * @param userId   接收人Id
     * @param recordId 相关数据id
     * @param type     通知类型
     * @param message  通知内容
     */
    public void addNotification(ID userId, ID recordId, NotificationTypeEnum type, String message) {
        addNotification(userId,recordId,type,message,true);
    }

    /**
     * 新增消息通知
     *
     * @param userId      接收人Id
     * @param recordId    相关数据id
     * @param type        通知类型
     * @param message     通知内容
     * @param sendWorkApp 是否同步发送至工作app上（企业微信，钉钉）
     *                    群发消息建议传false,整合userId集合后手动调用 sendWorkApp
     *
     */
    public void addNotification(ID userId, ID recordId, NotificationTypeEnum type, String message, boolean sendWorkApp) {
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("toUser", userId);
        dataMap.put("relatedRecord", recordId);
        dataMap.put("type", type.getType());
        dataMap.put("message", message);
        dataMap.put("unread", true);
        dataMap.put("fromUser", callerContext.getCallerId());
        super.saveOrUpdateRecord(SystemEntities.Notification, null, dataMap);

        //清除接收人的消息数量缓存
        redisUtil.remove(RedisKeyEnum.NOTIFICATION_COUNT.getKey(userId.getId()));

        if (sendWorkApp) {
            sendWorkApp(recordId,message,userId);
        }
    }

    /**
     * 发送至工作app消息（企业微信，钉钉）
     * @param userIds
     * @param message
     */
    private void sendWorkApp(ID recordId,String message,ID... userIds) {
        try {
            //发送钉钉消息
            sendDingTalkNotice(message, getDingTalkUserIdList(userIds));

            //发送企业微信消息
            sendWxWorkNotice(recordId,message, getWxWorkUserIdList(userIds));
        } catch (Exception e) {
            log.error("同步向app发送消息异常", e);
        }
    }

    /**
     * 新增结束流程类型消息
     *
     * @param recordId       数据id
     * @param messageEnum    消息类型
     * @param taskCreateUser 任务发起人
     */
    public void addApprovalNotification(ID recordId, MessageEnum messageEnum, ID taskCreateUser) {
        Entity entity = EntityHelper.getEntity(recordId.getEntityCode());
        QueryCache queryCache = pm.getQueryCache();
        String label = entity.getLabel();
        String recordName = queryCache.getIDName(recordId.getId()).getName();
        EntityRecord entityRecord = queryRecordById(recordId);

        ID ownerUser = null;
        if(entityRecord.getEntity().containsField(CommonFields.ownerUser)) {
            ownerUser = entityRecord.getFieldValue(CommonFields.ownerUser);
        }
        //给负责人发送消息
        String message = messageEnum.getMessage(label, recordName);
        if (ownerUser != null) {
            addNotification(ownerUser, recordId, NotificationTypeEnum.APPROVAL_NOTE, message);
        }
        //给提交人发送消息（没有负责人或者负责人和提交人不是同一个人的情况下发送）
        if (taskCreateUser != null && (ownerUser == null || !taskCreateUser.equals(ownerUser))) {
            addNotification(taskCreateUser, recordId, NotificationTypeEnum.APPROVAL_NOTE, message);
        }
    }

    /**
     * 新增结束流程类型消息
     */
    public void addApprovalNotification(ID recordId, MessageEnum messageEnum) {
        addApprovalNotification(recordId, messageEnum, null);
    }

    /**
     * 新增流程类型消息
     *
     * @param recordId    数据id
     * @param messageEnum 消息类型
     */
    public void addApprovalNotification(ID[] userIds, ID recordId, MessageEnum messageEnum) {
        if (ArrayUtil.isEmpty(userIds)) {
            return;
        }
        Entity entity = EntityHelper.getEntity(recordId.getEntityCode());
        QueryCache queryCache = pm.getQueryCache();
        String label = entity.getLabel();
        String recordName = queryCache.getIDName(recordId.getId()).getName();
        NotificationTypeEnum notificationTypeEnum;
        if (messageEnum == MessageEnum.APPROVAL_MSG_SEND) {
            notificationTypeEnum = NotificationTypeEnum.APPROVAL_SEND_COPY;
        } else {
            notificationTypeEnum = NotificationTypeEnum.APPROVAL_NOTE;
        }
        String message = messageEnum.getMessage(label, recordName);
        addNotification(userIds, recordId, notificationTypeEnum, message);

    }


    /**
     * 新增数据分配消息
     *
     * @param recordId  数据id
     * @param operator  操作人
     * @param ownerUser 原负责人
     * @param toUser    新负责人
     */
    public void addAssignNotification(ID recordId, ID operator, ID ownerUser, ID toUser) {
        if (ownerUser.equals(toUser)) {
            return;
        }
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        QueryCache queryCache = pm.getQueryCache();
        String label = entity.getLabel();
        String recordName = queryCache.getIDName(recordId.getId()).getName();
        String operatorName = queryCache.getIDName(operator.getId()).getName();
        String toUserName = queryCache.getIDName(toUser.getId()).getName();

        addNotification(ownerUser, recordId, NotificationTypeEnum.ASSIGN_MSG
                , MessageEnum.ASSIGN_MSG_TO_OWNER.getMessage(label, recordName, operatorName, toUserName));
        addNotification(toUser, recordId, NotificationTypeEnum.ASSIGN_MSG
                , MessageEnum.ASSIGN_MSG_TO_USER.getMessage(operatorName, label, recordName));
    }


    /**
     * 新增消息通知
     *
     * @param userIds  接收人Id数组
     * @param recordId 相关实体id
     * @param type     通知类型
     * @param message  通知内容
     */
    public void addNotification(ID[] userIds, ID recordId, NotificationTypeEnum type, String message) {
        for (ID userId : userIds) {
            addNotification(userId, recordId, type, message,false);
        }
        sendWorkApp(recordId,message,userIds);
    }

    /**
     * 更新消息数量
     */
    private void updateNoteCount() {
        redisUtil.remove(RedisKeyEnum.NOTIFICATION_COUNT.getKey(callerContext.getCallerId()));
        try {
            queryNoteCount();
        } catch (Exception e) {
            System.err.println("更新未读消息数量失败！");
            e.printStackTrace();
        }
    }


    /**
     * 获取当前用户消息
     */
    public List<Map<String, Object>> queryNotification(Boolean unread) {
        String filter = "toUser = '%s' " + (unread == null ? "" : "AND unread = %s");
        filter = String.format(filter, callerContext.getCallerId(), (unread != null && unread)?1:0 );
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(SystemEntities.Notification);
        querySchema.setFilter(filter);
        querySchema.setSort("createdOn DESC");
        querySchema.setSelectFields("fromUser,toUser,relatedRecord,message,type,unread,createdOn");
        return super.queryListMap(querySchema, new Pagination(1, 100));
    }

    /**
     * 获取当前用户消息数量
     */
    public int queryNoteCount() {
        String key = RedisKeyEnum.NOTIFICATION_COUNT.getKey(callerContext.getCallerId());

        Integer count = redisUtil.get(key);
        if (count == null) {
            String filter = String.format("unread = 1 AND toUser = '%s'", callerContext.getCallerId());
            List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.Notification, filter, null, null, null
                    , "notificationId");
            count = entityRecords.size();
            redisUtil.set(key, count);
        }
        return count;
    }


    /**
     * 阅读消息
     *
     * @param notificationId 消息Id
     */
    public void read(String notificationId) {
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("notificationId", notificationId);
        dataMap.put("unread", false);
        super.saveOrUpdateRecord(SystemEntities.Notification, ID.valueOf(notificationId), dataMap);

        updateNoteCount();
    }

    /**
     * 全部已读
     */
    public void readAll() {
        String filter = String.format("%s = 1 AND %s = '%s'", DbHelper.getQuotedIdentifier("unread"),DbHelper.getQuotedIdentifier("toUser"), callerContext.getCallerId());
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("unread", 0);
        pm.batchUpdate(SystemEntities.Notification,dataMap,filter);
        updateNoteCount();
    }


    /*****************************************短信通知相关*******************************************************/


    /**
     * 发送短信URL
     */
    private static String SEND_SMS_URL = "https://api-v4.mysubmail.com/sms/multisend";

    /**
     * 发送短信
     *
     * @param mobilePhone 收件人手机号码，多个手机号用英文逗号隔开
     * @param content     短信正文 请将短信正文控制在 1000 个字符以内
     */
    public void sendSMS(String mobilePhone, String content) {
        if (!checkSMSState() || StringUtils.isBlank(mobilePhone) || StringUtils.isBlank(content)) {
            return;
        }
        List<Map<String, String>> toList = Arrays.stream(mobilePhone.split(","))
                .filter(str -> StringUtils.isNotBlank(str) && str.matches(RegexHelper.MOBILE_PHONE))
                .map(str -> {
                    Map<String, String> map = new HashMap();
                    map.put("to", str);
                    return map;
                }).collect(Collectors.toList());

        SMSSetting smsSetting = systemSetting.getSmsSetting();
        HashMap<String, Object> formMap = new HashMap<>();
        formMap.put("appid", smsSetting.getAppId());
        formMap.put("multi", JSON.toJSONString(toList));
        formMap.put("content", smsSetting.getSignature() + content);
        formMap.put("signature", smsSetting.getAppKey());
        String body = HttpUtil.createPost(SEND_SMS_URL).form(formMap).execute().body();
        log.info("短信发送完成。短信内容：{}，发送结果：{}", content, body);
    }

    /**
     * 检查短信服务是否可用
     *
     * @return
     */
    public boolean checkSMSState() {
        SMSSetting smsSetting = systemSetting.getSmsSetting();

        return smsSetting.getOpenStatus() && StringUtils.isNotBlank(smsSetting.getAppId())
                && StringUtils.isNotBlank(smsSetting.getAppKey())
                && StringUtils.isNotBlank(smsSetting.getSignature());
    }


    /*****************************************邮件通知相关*******************************************************/


    /**
     * 发送邮件URL
     */
    private static String SEND_EMAIL_URL = "https://api-v4.mysubmail.com/mail/send";


    /**
     * 发送邮件
     *
     * @param to      收件人地址 (多个联系人用半角“,”,单次请求提交邮箱数量控制在100个以内
     * @param subject 邮件标题（100个字符以内）
     * @param text    纯文本邮件正文（5000个字符以内）
     */
    public void sendEmail(String to, String subject, String text) {
        if (!checkEmailState() || StringUtils.isBlank(to) || StringUtils.isBlank(subject)) {
            return;
        }
        //排除格式不正确的邮箱
        List<String> toList = Arrays.stream(to.split(","))
                .filter(str -> StringUtils.isNotBlank(str) && RegexHelper.isEmail(str))
                .collect(Collectors.toList());

        EmailSetting emailSetting = systemSetting.getEmailSetting();
        if (emailSetting.getSendType() == 1) {
            try {
                JavaMailHelper.sendEmail(emailSetting.getSmtpHost(), emailSetting.getSmtpPort(), emailSetting.getSmtpUseSSL(), emailSetting.getSmtpUseSTARTTLS(),
                        emailSetting.getSmtpUsername(), emailSetting.getSmtpPassword(), toList,
                        subject, text, false);
                return;
            } catch (MessagingException e) {
                log.error("邮件发送失败！", e);
                return;
            }
        }
        HashMap<String, Object> formMap = new HashMap<>();
        formMap.put("appid", emailSetting.getAppId());
        formMap.put("to", String.join(",", toList));
        formMap.put("from", emailSetting.getFrom());
        formMap.put("from_name", emailSetting.getFromName());
        formMap.put("subject", subject);
        formMap.put("text", text);
        formMap.put("signature", emailSetting.getAppKey());
        if (StringUtils.isNotBlank(emailSetting.getCc())) {
            formMap.put("cc", emailSetting.getCc());
        }
        String body = HttpUtil.createPost(SEND_EMAIL_URL).form(formMap).execute().body();
        JSONObject result = JSON.parseObject(body);
        log.info("发送邮件结果:{}", result);
    }

    public boolean checkEmailState() {
        EmailSetting emailSetting = systemSetting.getEmailSetting();
        if(!emailSetting.getOpenStatus()){
            return false;
        }
        if(emailSetting.getSendType() == 0){
            return StringUtils.isNotBlank(emailSetting.getAppId())
                    && StringUtils.isNotBlank(emailSetting.getAppKey())
                    && StringUtils.isNotBlank(emailSetting.getFrom());
        }else{
            return StringUtils.isNotBlank(emailSetting.getSmtpHost())
                    && StringUtils.isNotBlank(emailSetting.getSmtpUsername())
                    && StringUtils.isNotBlank(emailSetting.getSmtpPassword())
                    && emailSetting.getSmtpPort() != null;
        }
    }

    /*****************************************钉钉消息*******************************************************/

    /**
     * 钉钉消息通知
     *
     * @param message       文案
     * @param dingTalkUsers 钉钉用户集合
     */
    public void sendDingTalkNotice(String message, List<String> dingTalkUsers) {
        if (StrUtil.isBlank(message) || ArrayUtil.isEmpty(dingTalkUsers)) {
            return;
        }
        String users = dingTalkUsers.stream().collect(Collectors.joining(","));
        DingTalkSdk.sendMessage(message, users);
    }

    /**
     * 钉钉机器人消息
     *
     * @param robotWebhookUrl 机器人webhookurl
     * @param message         文案
     * @param sign            加签秘文
     */
    public void sendDingTalkRobotNotice(String robotWebhookUrl, String message, String sign) {
        if (StrUtil.hasBlank(robotWebhookUrl, message, sign)) {
            return;
        }
        DingTalkSdk.sendRobotMessage(robotWebhookUrl, message, sign);
    }

    /**
     * 检查钉钉服务是否可用
     *
     * @return
     */
    public boolean checkDingState() {
        DingTalkSetting dingTalkSetting = systemSetting.getDingTalkSetting();

        return dingTalkSetting != null && dingTalkSetting.getOpenStatus() && StringUtils.isNotBlank(dingTalkSetting.getDingTalkAgentId())
                && StringUtils.isNotBlank(dingTalkSetting.getDingTalkAppKey()) && StringUtils.isNotBlank(dingTalkSetting.getDingTalkAppSecret());
    }

    /*****************************************企业微信消息*******************************************************/

    /**
     * 企业微信消息通知
     *
     * @param message     文案
     * @param wxWorkUsers 企业微信用户集合
     */
    public void sendWxWorkNotice(ID recordId,String message, List<String> wxWorkUsers) {
        if (StrUtil.isBlank(message) || ArrayUtil.isEmpty(wxWorkUsers)) {
            return;
        }
        String users = wxWorkUsers.stream().collect(Collectors.joining("|"));
        //发送普通文字消息
        //WxWorkSdk.sendMessage(message, users);
        //发送卡片消息
        WxWorkSdk.sendCardMessage(recordId,message, users);
    }

    /**
     * 企业微信器人消息
     *
     * @param robotWebhookUrl 机器人webhookurl
     * @param message         文案
     */
    public void sendWxWordRobotNotice(String robotWebhookUrl, String message) {
        if (StrUtil.hasBlank(robotWebhookUrl, message)) {
            return;
        }
        WxWorkSdk.sendRobotMessage(robotWebhookUrl, message);
    }

    /**
     * 检查企业微信服务是否可用
     *
     * @return
     */
    public boolean checkWxWorkState() {
        WxWorkSetting wxWorkSetting = systemSetting.getWxWorkSetting();
        return wxWorkSetting != null && wxWorkSetting.getOpenStatus() && StringUtils.isNotBlank(wxWorkSetting.getWxWorkAgentId())
                && StringUtils.isNotBlank(wxWorkSetting.getWxWorkCorpId()) && StringUtils.isNotBlank(wxWorkSetting.getWxWorkCorpSecret());
    }


    /**
     * 根据UserId获取钉钉Id
     * @param userIds
     * @return
     */
    private List<String> getDingTalkUserIdList(ID... userIds) {
        if(userIds == null){
            return new ArrayList<>();
        }
        return Arrays.stream(userIds).map(userId -> {
            EntityRecord user = userService.getUserById(userId);
            if (user == null) {
                return null;
            }
            return user.<String>getFieldValue("dingTalkUserId");
        }).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
    }

    /**
     * 根据UserId获取企业微信Id
     * @param userIds
     * @return
     */
    private List<String> getWxWorkUserIdList(ID... userIds) {
        if(userIds == null){
            return new ArrayList<>();
        }
        return Arrays.stream(userIds).map(userId -> {
            EntityRecord user = userService.getUserById(userId);
            if (user == null) {
                return null;
            }
            return user.<String>getFieldValue("wxWorkUserId");
        }).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
    }

}
