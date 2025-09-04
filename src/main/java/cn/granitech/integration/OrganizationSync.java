package cn.granitech.integration;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.business.service.UserService;
import cn.granitech.business.task.HeavyTask;
import cn.granitech.exception.ServiceException;
import cn.granitech.integration.dingtalk.DingTalkOrganizationSync;
import cn.granitech.integration.dingtalk.DingTalkSdk;
import cn.granitech.integration.wxwork.WxWorkOrganizationSync;
import cn.granitech.integration.wxwork.WxWorkSdk;
import cn.granitech.util.MD5Helper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.application.WxWorkSetting;
import cn.granitech.web.pojo.approval.node.NodeRole;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;

import java.util.*;

/**
 * 组织机构同步信息
 *
 * @Author KanXiangGui
 * @Date 2023/11/30
 * @Description
 */
public abstract class OrganizationSync extends HeavyTask<Integer> {

    private ID defaultRole;    // 默认角色
    /**
     * 职位选项最大索引
     */
    private int maxValue = 0;
    /**
     * 账户开通信息对象
     */
    private List<Map<String, String>> accountInfo = new ArrayList<>();
    /**
     * 职位job选项缓存
     */
    private List<OptionModel> jobOptionModel;
    /**
     * 部门组织映射key：第三方部门ID 系统内部部门ID，便于查找第三方部门上下级的系统映射ID
     */
    private Map<String, String> departmentIdMapping = new HashMap<>();

    /**
     * 部门初次同步，有些部门新增后，由于顺序问题，找不到原部门映射关系，统一保存，统一修改部门映射
     */
    private Map<String, String> initDepartmentIdKey = new HashMap<>();

    private UserService userService;

    private CrudService crudService;

    private OptionManagerService optionManagerService;

    private PersistenceManager pm;

    private SystemSetting systemSetting;

    public OrganizationSync(ID defaultRole) {
        this.defaultRole = defaultRole;
        this.pm = SpringHelper.getBean(PersistenceManager.class);
        this.userService = SpringHelper.getBean(UserService.class);
        this.crudService = SpringHelper.getBean(CrudService.class);
        this.optionManagerService = SpringHelper.getBean(OptionManagerService.class);
        this.jobOptionModel = optionManagerService.getOptionList(SystemEntities.User, "jobTitle");
        this.systemSetting = SpringHelper.getBean(SystemSetting.class);
    }

    @Override
    protected Integer execute() {
        this.setTotal(fetchUsers().size());
        syncOrganizationInfo();
        return this.getSucceeded();
    }

    /**
     * 映射的部门ID字段
     */
    protected abstract String departmentField();

    /**
     * 映射的用户ID字段
     */
    protected abstract String userField();

    /**
     * 获取所有用户
     */
    protected abstract List<UserInfoBean> fetchUsers();

    /**
     * 获取所有部门
     *
     * @return
     */
    protected abstract List<DeptInfoBean> fetchDepts();

    /**
     * 发送消息
     *
     * @return
     */
    protected abstract void sendMessage(String message, String userId);

    /**
     * 同步组织信息
     */
    public void syncOrganizationInfo() {

        List<DeptInfoBean> deptInfoBeanList = fetchDepts();

        //整理第三方部门与本系统映射关系
        for (DeptInfoBean deptInfoBean : deptInfoBeanList) {
            if (isInterrupt()) {
                this.setInterrupted();
                break;
            }
            String externalDepartmentId = deptInfoBean.getExternalDepartmentId();
            String deptId = SystemEntityCodes.ROOT_DEPARTMENT_ID;

            //钉钉、企业微信顶级部门ID为1
            if (!"1".equals(externalDepartmentId)) {
                EntityRecord existDeptRecord = findExistDeptRecord(externalDepartmentId);
                deptId = existDeptRecord == null ? null : existDeptRecord.id().getId();
            }
            departmentIdMapping.put(externalDepartmentId, deptId);
        }

        //处理部门信息
        for (DeptInfoBean deptInfoBean : deptInfoBeanList) {
            if (isInterrupt()) {
                this.setInterrupted();
                break;
            }

            String externalDepartmentId = deptInfoBean.getExternalDepartmentId();
            EntityRecord deptRecord;

            //钉钉、企业微信顶级部门ID为1
            if ("1".equals(externalDepartmentId)){
                deptRecord = crudService.queryRecordById(ID.valueOf(SystemEntityCodes.ROOT_DEPARTMENT_ID));
            }else {
                String parentId = deptInfoBean.getParentDepartmentId();
                deptRecord = crudService.newRecord(SystemEntities.Department);
                String inDeptId = departmentIdMapping.getOrDefault(parentId, SystemEntityCodes.ROOT_DEPARTMENT_ID);
                //找不到原先部门映射，先用顶级部门暂存，下一步再处理
                if (StrUtil.isBlank(inDeptId)){
                    inDeptId = SystemEntityCodes.ROOT_DEPARTMENT_ID;
                    initDepartmentIdKey.put(deptInfoBean.getExternalDepartmentId(),deptInfoBean.getParentDepartmentId());
                }
                deptRecord.setFieldValue("parentDepartmentId", inDeptId);
            }

            String deptId = departmentIdMapping.get(externalDepartmentId);
            deptRecord.setFieldValue("departmentName", deptInfoBean.getDepartmentName());
            deptRecord.setFieldValue(departmentField(), deptInfoBean.getExternalDepartmentId());
            deptRecord.setFieldValue("description", deptInfoBean.getDescription());

            ID departmentId = crudService.saveOrUpdateRecord(deptId == null ? null : ID.valueOf(deptId), deptRecord);
            //更新部门映射
            departmentIdMapping.put(externalDepartmentId, String.valueOf(departmentId));
        }

        //部门新增后找不到原部门映射关系，这里再次做处理
        for (String thirdDepartmentKey : initDepartmentIdKey.keySet()) {
            if (departmentIdMapping.containsKey(thirdDepartmentKey)){
                //本地系统的部门id
                String deptId = departmentIdMapping.get(thirdDepartmentKey);
                EntityRecord deptRecord = crudService.queryRecordById(ID.valueOf(deptId));

                //原先映射部门Id
                String thirdDeptId = initDepartmentIdKey.get(thirdDepartmentKey);
                deptRecord.setFieldValue("parentDepartmentId", departmentIdMapping.get(thirdDeptId));
                crudService.update(deptRecord);
            }
        }

        //第三方部门删除处理
        List<EntityRecord> departmentList = crudService.queryListRecord(SystemEntities.Department, null, null, "[departmentId]", null);
        for (EntityRecord entityRecord : departmentList) {
            ID departmentId = entityRecord.id();
            String externalDepartmentId = entityRecord.getFieldValue(departmentField());
            if (!departmentIdMapping.containsValue(departmentId.getId()) && StrUtil.isNotBlank(externalDepartmentId)) {
                String filter = String.format(" departmentId = '%s' ", departmentId.getId());
                List<EntityRecord> userLists = crudService.queryListRecord(SystemEntities.User, filter, null, null, null);
                //底下无用户删除部门
                if (userLists.isEmpty()) {
                    crudService.delete(departmentId);
                } else {
                    //有用户，系统映射部门字段置空
                    entityRecord.setFieldValue(departmentField(), null);
                    crudService.update(entityRecord);
                }
            }
        }

        //处理用户信息
        List<UserInfoBean> userInfoBeanList = fetchUsers();
        for (UserInfoBean userInfoBean : userInfoBeanList) {

            if (isInterrupt()) {
                this.setInterrupted();
                break;
            }
            EntityRecord existUserRecord = findExistUserRecord(userInfoBean.getExternalUserId());
            if (existUserRecord == null) {
                existUserRecord = crudService.newRecord(SystemEntities.User);
                setUserInfoFields(existUserRecord, userInfoBean, true);
                ID saveRecordId = crudService.saveOrUpdateRecord(null, existUserRecord);
                saveUserRole(saveRecordId);
            } else {
                setUserInfoFields(existUserRecord, userInfoBean, false);
                crudService.saveOrUpdateRecord(existUserRecord.id(), existUserRecord);
            }

            this.addCompleted();
        }
        userService.reloadCache();

        //更新部门负责人信息
        for (DeptInfoBean deptInfoBean : deptInfoBeanList) {
            List<String> leaderIdList = deptInfoBean.getLeaderIdList();
            if ((leaderIdList != null) && !leaderIdList.isEmpty()) {
                EntityRecord existDeptRecord = findExistDeptRecord(deptInfoBean.getExternalDepartmentId());
                if (existDeptRecord != null) {
                    ID pricipalId = getFirstUserIdOfLeadIdList(leaderIdList);
                    if (pricipalId != null) {
                        existDeptRecord.setFieldValue(UserService.DPT_OWNER_USER, pricipalId);
                        crudService.saveOrUpdateRecord(existDeptRecord.id(), existDeptRecord);
                    }
                }
            }
        }
        userService.buildDepartmentTree(true);  //强制更新部门树缓存数据

        //发送账户开通消息
        sendAccountNotification();
    }

    private ID getFirstUserIdOfLeadIdList(List<String> leaderIdList) {
        return userService.getUserIdByExternalId(userField(), leaderIdList.get(0));
    }

    /**
     * 给新用户赋角色
     */
    private void saveUserRole(ID userId) {
        if (defaultRole == null) {
            List<NodeRole> nodeRoleList = new ArrayList<>();
            if (this instanceof WxWorkOrganizationSync) {
                WxWorkSetting wxWorkSetting = WxWorkSdk.getWxWorkConfig();
                nodeRoleList = wxWorkSetting.getNodeRole();
            }
            if (this instanceof DingTalkOrganizationSync) {
                DingTalkSetting dingTalkSetting = DingTalkSdk.getDingTalkConfig();
                nodeRoleList = dingTalkSetting.getNodeRole();
            }
            defaultRole = CollectionUtil.isNotEmpty(nodeRoleList) ? nodeRoleList.get(0).getId() : null;
        }

        if (defaultRole != null) {
            if (SystemEntityCodes.ROLE_CODE != defaultRole.getEntityCode()) {
                throw new ServiceException("传入的默认角色有误！");
            }
            userService.updateTeamOrRoleUser(defaultRole, userId, true);
        }
    }

    /**
     * 发送账户开通信息
     */
    private void sendAccountNotification() {
        String appName= systemSetting.getAppName();
        for (Map<String, String> accountMap : accountInfo) {
            String loginName = accountMap.get("loginName");
            String loginPwd = accountMap.get("loginPwd");
            String externalUserId = accountMap.get("externalUserId");
            String message = String.format("【账号开通】您的[%s]账号开通成功。您的登录账号为：[%s]，初始密码为：[%s]。\n" + "为了保障您的账户安全，建议您尽快登录并修改密码。如需帮助，请联系客服支持团队。\n" + "\n" + "祝您生活愉快！", appName, loginName, loginPwd);
            sendMessage(message, externalUserId);
        }
    }

    /**
     * 第三方信息给系统用户赋值
     */
    private void setUserInfoFields(EntityRecord userRecord, UserInfoBean userInfoBean, boolean isSave) {
        if (isSave) {
            handleNewUser(userRecord, userInfoBean);
        }

        ID oldDepartmentId = userRecord.getFieldValue("departmentId");
        String newDepartmentId = departmentIdMapping.get(userInfoBean.getDepartmentId());
        //如果部门有变动，数据需要冲洗
        if (oldDepartmentId!=null && (!oldDepartmentId.equals(newDepartmentId))) {
            refreshDepartment(userRecord.id().getId(), oldDepartmentId.getId(), newDepartmentId);
        }

        userRecord.setFieldValue("userName", userInfoBean.getUserName());
        userRecord.setFieldValue("email", userInfoBean.getEmail());
        userRecord.setFieldValue("mobilePhone", userInfoBean.getMobilePhone());
        userRecord.setFieldValue("departmentId", newDepartmentId);
        userRecord.setFieldValue(userField(), userInfoBean.getExternalUserId());
        userRecord.setFieldValue("disabled", false);

        //职位
        if (StrUtil.isNotBlank(userInfoBean.getJobTitle())) {
            userRecord.setFieldValue("jobTitle", getJobTitleValue(userInfoBean.getJobTitle()));
            optionManagerService.reloadOptionsByField(SystemEntities.User, "jobTitle");
        }

    }

    /**
     * 新用户逻辑
     */
    private void handleNewUser(EntityRecord userRecord, UserInfoBean userInfoBean) {
        String loginName = findExistLoginName(userInfoBean.getUserName().trim());
        String randomPw = RandomUtil.randomString(6);
        String password = MD5Helper.md5HexForSalt(randomPw, loginName);
        userRecord.setFieldValue("loginName", loginName);
        userRecord.setFieldValue("loginPwd", password);
        //账户开通信息
        Map<String, String> userMap = new HashMap<>();
        userMap.put("loginName", loginName);
        userMap.put("loginPwd", randomPw);
        userMap.put("externalUserId", userInfoBean.getExternalUserId());
        accountInfo.add(userMap);
    }

    /**
     * 冲洗变动人员部门
     */
    private void refreshDepartment(String ownerUser, String oldDepartmentId, String newDepartmentId) {
        if (StrUtil.hasEmpty(ownerUser, oldDepartmentId, newDepartmentId)) {
            return;
        }
        MetadataManager metadataManager = pm.getMetadataManager();
        Collection<Entity> entitySet = metadataManager.getEntitySet();
        for (Entity entity : entitySet) {
            if (entity.isAuthorizable()) {
                System.out.println("正在冲洗的数据表：" + entity.getName());
                String rawFilter = String.format(" ownerUser='%s' and ownerDepartment='%s' ", ownerUser, oldDepartmentId);
                pm.batchAssign(entity.getName(), rawFilter, ID.valueOf(newDepartmentId), ID.valueOf(ownerUser));
            }
        }
    }

    /**
     * 查找是否存在相同的登录名
     */
    private String findExistLoginName(String userName) {
        String filter = String.format(" userName ='%s' and %s is null ", userName, userField());
        EntityRecord userRecord = crudService.queryOneRecord(SystemEntities.User, filter, null, " [loginName] DESC ", "userId", "loginName");
        if (userRecord != null) {
            String loginName = userRecord.getFieldValue("loginName");
            return incrementLoginName(loginName);
        }
        return userName;
    }

    /**
     * 相同登录名称递增
     *
     * @param originalName 登录名
     * @return
     */
    public static String incrementLoginName(String originalName) {
        // 从字符串中提取数字部分
        String prefix = originalName.replaceAll("[0-9]", "");
        String suffix = originalName.replaceAll("[^0-9]", "");

        // 如果没有数字部分，则从1开始
        int number = suffix.isEmpty() ? 1 : Integer.parseInt(suffix) + 1;
        String newSuffix = String.valueOf(number);

        // 返回新字符串
        return prefix + newSuffix;
    }

    /**
     * 获取职位值
     */
    private int getJobTitleValue(String jobTitle) {
        int jobTitleValue = findJobTitleValue(jobTitle);

        if (jobTitleValue == -1) {
            jobTitleValue = saveNewOption(jobTitle);
        }
        return jobTitleValue;
    }

    /**
     * 找职位的选项值
     */
    private int findJobTitleValue(String jobTitle) {
        this.jobOptionModel = optionManagerService.getOptionList(SystemEntities.User, "jobTitle");

        for (OptionModel optionModel : jobOptionModel) {
            Integer optValue = optionModel.getValue();
            if (maxValue < optValue) {
                maxValue = optValue;
            }
        }

        for (OptionModel optionModel : jobOptionModel) {
            if (Objects.equals(optionModel.getLabel(), jobTitle)) {
                return optionModel.getValue();
            }
        }

        return -1;
    }

    /**
     * 保存新的职位
     */
    public int saveNewOption(String optionKey) {
        maxValue += 1;
        EntityRecord optionRecord = crudService.newRecord(SystemEntities.OptionItem);
        optionRecord.setFieldValue("entityName", SystemEntities.User);
        optionRecord.setFieldValue("fieldName", "jobTitle");
        optionRecord.setFieldValue("label", optionKey);
        optionRecord.setFieldValue("value", maxValue);
        optionRecord.setFieldValue("displayOrder", maxValue);
        crudService.createRecord(optionRecord);
        /* 重新加载缓存 */
        optionManagerService.reloadOptionsByField(SystemEntities.User, "jobTitle");

        return maxValue;
    }

    /**
     * 查询部门记录
     */
    private EntityRecord findExistDeptRecord(String externalDeptId) {
        String filter = String.format(" %s ='%s' ", departmentField(), externalDeptId);
        return crudService.queryOneRecord(SystemEntities.Department, filter, null, null);
    }

    /**
     * 查询用户记录
     */
    private EntityRecord findExistUserRecord(String externalUserId) {
        String filter = String.format(" %s ='%s'  ", userField(), externalUserId);
        return crudService.queryOneRecord(SystemEntities.User, filter, null, null);
    }

}
