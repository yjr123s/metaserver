package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.pojo.ResponseBean;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预警业务接口
 */
@RestController
@RequestMapping("/earlyWarning")
public class EarlyWarningController {
    @Autowired
    private CrudService crudService;
    @Autowired
    private PersistenceManager pm;
    @PostMapping("/updateUnread")
    public ResponseBean updateEarlyWarning(@RequestBody ID notificationId){
        String filter=String.format("notificationId = '%s'", notificationId.getId());
        EntityRecord entityRecord = crudService.queryOneRecord(SystemEntities.Notification, filter, null, null, null);
        entityRecord.setFieldValue("unread",false);
        crudService.updateRecord(entityRecord);
        return ResponseHelper.ok();
    }
    @PostMapping("/updateSalaryNotice")
    public ResponseBean updateSalaryNotice(@RequestBody ID salaryNoticeInfoid){
        String filter=String.format("salary_notice_infoId = '%s'", salaryNoticeInfoid.getId());
        EntityRecord entityRecord = crudService.queryOneRecord("Salary_notice_info", filter, null, null, null);
        entityRecord.setFieldValue("status",2);
        entityRecord.setFieldValue("read_time",new Date());
        crudService.updateRecord(entityRecord);
        return ResponseHelper.ok();
    }
    /**
     * 修改消息提醒间隔时长
     * @param data
     * @return
     */
    @Transactional
    @PostMapping("/updateNotificationReminderIntervalDuration")
    public ResponseBean<?> queryUserDetailsByDepartmentId(@RequestBody Map<String, Object> data) {
        String notificationId = String.valueOf(data.get("notificationId"));
        String salaryNoticeInfoId = String.valueOf(data.get("salaryNoticeInfoId"));
        String reminderInterval = String.valueOf(data.get("reminderInterval"));

        // 预警 修改间隔时间
        if (StringUtils.isNotBlank(notificationId)) {
            String notificationIds = Arrays.stream(notificationId.split(","))
                    .map(item -> "'" + item + "'")
                    .collect(Collectors.joining(","));
            String filter = String.format("notificationId in (%s)", notificationIds);
            List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.Notification, filter, null, null, null, null);
            for (EntityRecord entityRecord : entityRecords) {
                try {
                    entityRecord.setFieldValue("reminder_interval_duration", reminderInterval);
                    entityRecord.setFieldValue("modifiedOn", new Date());
                    pm.update(entityRecord);
                } catch (IllegalArgumentException e) {
                    if (e.getMessage() != null && e.getMessage().contains("Record is unmodified")) {
                        continue;
                    }
                    throw e;
                } catch (Exception e) {
                    throw e;
                }
            }
        }

        // 重要通知消息 修改间隔时间
        if (StringUtils.isNotBlank(salaryNoticeInfoId)) {
            String salaryNoticeInfoIds = Arrays.stream(salaryNoticeInfoId.split(","))
                    .map(item -> "'" + item + "'")
                    .collect(Collectors.joining(","));
            String filter = String.format("salary_notice_infoId in (%s)", salaryNoticeInfoIds);
            List<EntityRecord> entityRecords = crudService.queryListRecord("Salary_notice_info", filter, null, null, null, null);

            for (EntityRecord entityRecord : entityRecords) {
                try {
                    entityRecord.setFieldValue("reminder_interval_duration", reminderInterval);
                    entityRecord.setFieldValue("modifiedOn", new Date());
                    pm.update(entityRecord);
                } catch (IllegalArgumentException e) {
                    if (e.getMessage() != null && e.getMessage().contains("Record is unmodified")) {
                        continue;
                    }
                    throw e;
                } catch (Exception e) {
                    throw e;
                }
            }
        }

        return ResponseHelper.ok();
    }
}
