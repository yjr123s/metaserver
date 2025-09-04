package cn.granitech.interceptor;

import cn.granitech.business.service.ApprovalService;
import cn.granitech.business.service.RightManager;
import cn.granitech.business.service.ShareAccessService;
import cn.granitech.business.service.UserService;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.EntityRightEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/28 16:38
 * @Version: 1.0
 */

@Service
public class CallerContext {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    UserService userService;

    @Resource
    RightManager rightManager;

    @Resource
    ShareAccessService shareAccessService;

    @Resource
    ApprovalService approvalService;


    private ThreadLocal<String> callerIdLocal = new ThreadLocal<>();

    /**
     * 登录用户的部门id
     * 第一次调用时查询
     */
    private ThreadLocal<String> departmentIdLocal = new ThreadLocal<>();

    /**
     * 国际化语言设置
     *
     */
    private ThreadLocal<String> languageLocal = new ThreadLocal<>();

    /**
     * 释放引用对象
     */
    public void cleanThreadLocal() {
        callerIdLocal.remove();
        departmentIdLocal.remove();
        languageLocal.remove();
    }

    public String getLanguage() {
        return languageLocal.get();
    }

    public void setLanguage(String language) {
        this.languageLocal.set(language.toLowerCase());
    }

    public String getDepartmentId() {
        if(getCallerId()!=null && StringUtils.isBlank(departmentIdLocal.get())){
            ID departmentId = userService.getDepartmentIdOfUser(ID.valueOf(callerIdLocal.get()));
            departmentIdLocal.set(departmentId.toString());
        }
        return departmentIdLocal.get();
    }

    public ID getDepartmentID() {
        return ID.valueOf(getDepartmentId());
    }

    public void setDepartmentIdLocal(String departmentId) {
        departmentIdLocal.set(departmentId);
    }

    public void setCallerId(String callerId) {
        callerIdLocal.set(callerId);
    }

    public String getCallerId() {
        return callerIdLocal.get();
    }

    public ID getCallerID() {
        return ID.isId(callerIdLocal.get())?ID.valueOf(callerIdLocal.get()):null;
    }



    /**
     * 检查系统权限
     */
    public boolean checkSystemRight(SystemRightEnum role){
        boolean checkResult = rightManager.getFunctionRight(role);
        checkRightLog(checkResult,"检查系统权限：" + role.getCode());
        return checkResult;
    }

    /**
     * 检查系统权限
     */
    public boolean checkSystemRight(String roleCode){
        boolean checkResult = rightManager.getFunctionRight(roleCode);
        checkRightLog(checkResult,"检查系统权限：" + roleCode);
        return checkResult;
    }

    /**
     * 检查实体数据新增权限
     */
    public boolean checkCreateRight(EntityRecord entityRecord){
        boolean checkResult = rightManager.checkEntityRight(entityRecord,EntityRightEnum.create);
        checkRightLog(checkResult,"检查实体数据新增权限：" + entityRecord.getEntity().getName());
        return checkResult;
    }
    /**
     * 检查实体数据编辑权限
     */
    public boolean checkUpdateRight(EntityRecord entityRecord) {
        //如果是明细实体，校验主实体的权限。
        ID recordId = entityRecord.getEntity().isDetailEntityFlag() ? entityRecord.getFieldValue(entityRecord.getEntity().getMainDetailField().getName()) : entityRecord.id();
        boolean checkResult = rightManager.checkEntityRight(entityRecord, EntityRightEnum.update)
                || shareAccessService.getShareRight(recordId, true)
                || approvalService.containsApprover(recordId);
        checkRightLog(checkResult,"检查实体数据编辑权限：" + entityRecord.id());
        return checkResult;
    }

    /**
     * 检查实体数据删除权限
     */
    public boolean checkDeleteRight(EntityRecord entityRecord){
        boolean checkResult = rightManager.checkEntityRight(entityRecord,EntityRightEnum.delete);
        checkRightLog(checkResult,"检查实体数据删除权限：" + entityRecord.id());
        return checkResult;
    }
    /**
     * 检查实体数据分配权限
     */
    public boolean checkAssignRight(EntityRecord entityRecord){
        boolean checkResult = rightManager.checkEntityRight(entityRecord,EntityRightEnum.assign);
        checkRightLog(checkResult,"检查实体数据分配权限：" + entityRecord.id());
        return checkResult;
    }

    /**
     * 检查实体数据共享权限
     */
    public boolean checkShareRight(EntityRecord entityRecord) {
        boolean checkResult = rightManager.checkEntityRight(entityRecord, EntityRightEnum.share);
        checkRightLog(checkResult, "检查实体数据共享权限：" + entityRecord.id());
        return checkResult;
    }

    /**
     * 检查实体数据的查看权限(包括共享)
     */
    public boolean checkQueryRight(EntityRecord entityRecord) {
        //如果是明细实体，校验主实体的权限。
        ID recordId = entityRecord.getEntity().isDetailEntityFlag() ? entityRecord.getFieldValue(entityRecord.getEntity().getMainDetailField().getName()) : entityRecord.id();
        //检查数据是否由当前用户进行审批
        if (approvalService.containsApprover(recordId)) {
            return true;
        }
        //检查是否有审批抄送当前用户
        if (approvalService.containsCC((recordId))) {
            return true;
        }
        //检查当前用户是否审批过
        if (approvalService.containsApproved((recordId))) {
            return true;
        }
        boolean checkResult = shareAccessService.getShareRight(recordId, false) || rightManager.checkEntityRight(entityRecord, EntityRightEnum.query);
        checkRightLog(checkResult,"检查数据查看权限：" + entityRecord.id());
        return checkResult;
    }


    /**
     * 检查实体数据基础的查看权限
     */
    public boolean checkQueryRight(int entityCode){
        try {
            Integer entityRight = rightManager.getEntityRight(EntityRightEnum.query.getCode(entityCode));
            boolean checkResult = entityRight!=0;
            checkRightLog(checkResult,"检查实体数据基础的查看权限：" + entityCode);
            return checkResult;
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }


    /**
     * 输出下检查失败日志，方便调试
     * @param checkResult 检查结果
     * @param rightName 权限名称
     */
    private void checkRightLog(boolean checkResult,String rightName){
        if(!checkResult){
            log.error("无权限:{}",rightName);
        }
//        else {
//            log.info("有权限:{}",rightName);
//        }
    }


}
