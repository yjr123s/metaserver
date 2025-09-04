package cn.granitech.business.service;

import cn.granitech.aop.annotation.CrudAspectAnnotation;
import cn.granitech.business.plugins.expand.ShareAspectService;
import cn.granitech.business.plugins.expand.UnShareAspectService;
import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.DbHelper;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.Cascade;
import cn.hutool.core.collection.CollUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author KanXiangGui
 * @Date 2023/9/5
 * @Description
 */
@Service
public class ShareAccessService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    public static final String SHARE_ENTITY_CODE = "entityCode";
    public static final String SHARE_ENTITY_ID = "entityId";
    public static final String SHARE_TO = "shareTo";
    public static final String SHARE_WITH_UPDATE = "withUpdate";
    public static final int SHARE_WITH_EVERYONE = 1;
    public static final int SHARE_WITH_APPOINT = 2;


    @Resource
    CrudService crudService;

    @Resource
    UserService userService;

    @Resource
    PluginService pluginService;

    /**
     * 生成共享阅读权限筛选条件字符串
     *
     * @param entityCode 实体代码
     * @param idField    实体的ID字段
     * @return 筛选条件字符串
     */
    public String getShareReadRightFilter(int entityCode, Field idField) {
        Entity entity = EntityHelper.getEntity(entityCode);
        if (entity.isAuthorizable()) {
            return buildShareReadRightFilter(idField);
        }
        return "";
    }

    /**
     * 构建共享阅读权限筛选条件字符串
     *
     * @param idField 实体的ID字段
     * @return 筛选条件字符串
     */
    private String buildShareReadRightFilter(Field idField) {
        //登录人
        ID callerId = callerContext.getCallerID();
        //部门
        ID departmentID = callerContext.getDepartmentID();
        //角色
        List<ID> roleIds = userService.getRoleIDListOfUser(callerId);
        //团队
        List<ID> teamIds = userService.getTeamIDListOfUser(callerId);
        List<ID> shareComponents = new ArrayList<>();
        shareComponents.add(callerId);
        shareComponents.add(departmentID);
        if (!roleIds.isEmpty()) {
            shareComponents.addAll(roleIds);
        }
        if (!teamIds.isEmpty()) {
            shareComponents.addAll(teamIds);
        }
        String sharesStr = shareComponents.stream().map(ID::getId).collect(Collectors.joining("','", "'", "'"));
        // Build the final query
        return String.format("%s IN (SELECT %s FROM %s WHERE %s IN (%s))", idField.getName(), SHARE_ENTITY_ID, SystemEntities.ShareAccess, SHARE_TO, sharesStr);
    }

    /**
     * 校验共享数据权限
     *
     * @param recordId
     * @param isUpdate
     * @return
     */
    public boolean getShareRight(ID recordId, boolean isUpdate) {
        if (recordId == null) {
            return false;
        }
        String callerId = callerContext.getCallerId();
        String filter = String.format(" %s = '%s' and %s ='%s' ", SHARE_ENTITY_ID, recordId.getId(), SHARE_TO, callerId);
        EntityRecord shareRecord = super.queryOneRecord(SystemEntities.ShareAccess, filter, null, null);
        if (shareRecord != null) {
            return !isUpdate || (boolean) shareRecord.getFieldValue(SHARE_WITH_UPDATE);
        }
        return false;
    }

    /**
     * 取消共享
     *
     * @param shareRecordsId 共享ID集
     * @param shareUsersId   共享对象集
     * @return
     */
    @Transactional
    @CrudAspectAnnotation(UnShareAspectService.class)
    public int cancelShareRecord(Integer userType, List<String> shareRecordsId, List<String> shareUsersId) {
        if (shareRecordsId == null) {
            throw new ServiceException("参数异常！");
        }

        int successCount = 0;
        for (String shareId : shareRecordsId) {
            ID recordId = ID.valueOf(shareId);
            if (userType == SHARE_WITH_EVERYONE) {
                // 全部用户
                successCount += cancelShareRecordForAllUsers(recordId);
            } else if (userType == SHARE_WITH_APPOINT && shareUsersId != null) {
                //传入可能是部门团队角色的id
                List<ID> userIds = new ArrayList<>();
                shareUsersId.forEach(id -> userIds.addAll(userService.getUserListById(ID.valueOf(id))));
                // 指定用户
                for (ID userId : userIds) {
                    successCount += cancelShareRecordForUser(recordId, userId);
                }
            }
        }
        return successCount;
    }

    /**
     * 批量取消共享全部用户数据
     *
     * @return
     */
    private int cancelShareRecordForAllUsers(ID recordId) {
        String filter = String.format("%s = '%s'", DbHelper.getQuotedIdentifier(SHARE_ENTITY_ID), recordId.getId());
        //删除共享数据
        List<String> batchDeleteRecord = super.batchDeleteRecord(SystemEntities.ShareAccess, filter);
        if (CollUtil.isNotEmpty(batchDeleteRecord)) {
            TriggerService triggerService = pluginService.getTriggerService();
            if (triggerService != null)
                triggerService.executeTrigger(TriggerWhenEnum.UNSHARE, recordId,triggerService.getTriggerLock());
        }
        return batchDeleteRecord.size();
    }

    /**
     * 批量取消共享指定用户数据
     *
     * @return
     */
    private int cancelShareRecordForUser(ID recordId, ID shareUserId) {
        EntityRecord entityRecord = super.queryRecordById(recordId, CommonFields.ownerUser, CommonFields.ownerDepartment);
        //源数据是否存在、权限校验
        if (entityRecord != null && callerContext.checkShareRight(entityRecord)) {
            String filter = String.format("%s = '%s' and %s = '%s'", SHARE_ENTITY_ID, recordId.getId(), SHARE_TO, shareUserId);
            //共享数据查询
            EntityRecord shareRecord = super.queryOneRecord(SystemEntities.ShareAccess, filter, null, null);

            if (shareRecord != null) {
                super.deleteRecord(shareRecord.id());
                TriggerService triggerService = pluginService.getTriggerService();
                if (triggerService != null)
                    triggerService.executeTrigger(TriggerWhenEnum.UNSHARE, recordId,triggerService.getTriggerLock());
                return 1;
            }

        }
        return 0;
    }


    /**
     * 数据共享
     *
     * @param shareRecordsId 数据集ID
     * @param shareUsersId   共享给对象集
     * @param cascades       关联对象集
     * @param withUpdate     权限
     * @return
     */
    @Transactional
    @CrudAspectAnnotation(ShareAspectService.class)
    public int shareRecord(List<String> shareRecordsId, List<String> shareUsersId, List<Cascade> cascades, boolean withUpdate) {
        if (shareRecordsId == null || shareUsersId == null) {
            throw new ServiceException("参数异常！");
        }

        //传入可能是部门团队角色的id
        List<ID> userIds = new ArrayList<>();
        shareUsersId.forEach(id -> userIds.addAll(userService.getUserListById(ID.valueOf(id))));

        int successCount = 0;
        for (String shareRecord : shareRecordsId) {
            ID recordId = ID.valueOf(shareRecord);
            for (ID shareUserId : userIds) {
                boolean isSuccessful = saveShareRecord(recordId, shareUserId, withUpdate);
                if (!isSuccessful && shareRecordsId.size() == 1) {
                    log.info("当前数据异常,record={}", recordId);
                    throw new ServiceException("当前用户权限不足！");
                }
                successCount++;
                List<EntityRecord> entityRecords = crudService.queryCascadeRecordList(recordId, cascades);
                // 级联分享对象
                for (EntityRecord casRecords : entityRecords) {
                    saveShareRecord(casRecords.id(), shareUserId, withUpdate);
                }
            }
        }
        return successCount;
    }

    /**
     * 保存分享记录
     *
     * @param recordId   实体记录ID
     * @param userId     分享人
     * @param withUpdate 更新权限
     */
    public boolean saveShareRecord(ID recordId, ID userId, boolean withUpdate) {
        if (recordId == null || recordId == userId) {
            return false;
        }
        //查询要分享数据是否存在
        EntityRecord findRecord = crudService.queryById(recordId, CommonFields.ownerUser, CommonFields.ownerDepartment);
        if (findRecord != null && callerContext.checkShareRight(findRecord)) {
            String filter = String.format(" %s = '%s' and %s = '%s' ", SHARE_ENTITY_ID, recordId.getId(), SHARE_TO, userId);
            //查询分享记录是否存在
            EntityRecord shareRecord = crudService.queryOneRecord(SystemEntities.ShareAccess, filter, null, null);
            if (shareRecord == null) {
                EntityRecord newRecord = pm.newRecord(SystemEntities.ShareAccess);
                newRecord.setFieldValue(SHARE_ENTITY_CODE, findRecord.getEntity().getEntityCode());
                newRecord.setFieldValue(SHARE_ENTITY_ID, recordId.getId());
                newRecord.setFieldValue(SHARE_TO, userId);
                newRecord.setFieldValue(SHARE_WITH_UPDATE, withUpdate);
                super.createRecord(newRecord);
            } else {
                if(((boolean) shareRecord.getFieldValue(SHARE_WITH_UPDATE)) != withUpdate){
                    shareRecord.setFieldValue(SHARE_WITH_UPDATE, withUpdate);
                    super.updateRecord(shareRecord);
                }
            }
            //共享成功触发器
            TriggerService triggerService = pluginService.getTriggerService();
            if (triggerService != null)
                triggerService.executeTrigger(TriggerWhenEnum.SHARE, recordId,triggerService.getTriggerLock());
            return true;
        }
        return false;
    }
}
