package cn.granitech.business.service;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.SessionFingerprint;
import cn.granitech.interceptor.SessionIPChecker;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.RecordQuery;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.ReferenceListCacheEO;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ReferenceList;
import cn.granitech.web.pojo.approval.node.NodeRole;
import cn.granitech.web.pojo.vo.UserInfoVO;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/10/26 18:02
 * @Version: 1.0
 */

@Service
public class UserService extends BaseService {

    public static final String USER_ID = "userId";
    public static final String USER_NAME = "userName";
    public static final String DISABLED = "disabled";
    public static final String DEPARTMENT_ID = "departmentId";
    public static final String JOB_TITLE = "jobTitle";
    public static final String MOBILE_PHONE = "mobilePhone";
    public static final String EMAIL = "email";
    public static final String DEPARTMENT_NAME = "departmentName";
    public static final String PARENT_DEPARTMENT_ID = "parentDepartmentId";
    public static final String DPT_OWNER_USER = "departmentOwnerUser";
    public static final String DING_DEPARTMENT_ID = "dingDepartmentId";
    public static final String WX_WORK_DEPARTMENT_ID = "wxWorkDepartmentId";
    //User字段
    public static final String OWNER_TEAM = "ownerTeam";
    //User字段
    public static final String JOB_POSITION = "jobPosition";
    //User的角色字段
    public static final String ROLES = "roles";
    public static final String LOGIN_NAME = "loginName";
    public static final String LOGIN_PWD = "loginPwd";


    @Autowired
    CrudService crudService;

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    RevisionHistoryService revisionHistoryService;

    @Resource
    RightManager rightManager;

    @Resource
    SystemService systemService;

    @Resource
    RedisUtil redisUtil;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    //线程安全
    private final Map<ID, EntityRecord> _userCache = new ConcurrentHashMap<>(50000);
    private final Map<ID, EntityRecord> _departmentCache = new LinkedHashMap<>(5000);

    public EntityRecord getUserById(ID userId) {
        if (userId == null) {
            return null;
        }

        return _userCache.get(userId);
    }

    public ID getUserIdByExternalId(String externalIdName, String externalId) {
        for (EntityRecord user : _userCache.values()) {
            if ( externalId.equalsIgnoreCase(user.getFieldValue(externalIdName)) ) {
                return user.id();
            }
        }

        return null;
    }


    private int maxNum = 1000;
    private int pageCount;

    // TODO 系统原有方法 调用 方法名为 loadUserCache 因添加新的方式解决则修改了方法名
    private void loadUserCache_old() {
        RecordQuery recordQuery = pm.createRecordQuery();
        List<EntityRecord> userList = recordQuery.query(SystemEntities.User, null, null, null, null);
        _userCache.clear();
        for (EntityRecord user : userList) {
            _userCache.put((ID) user.getFieldValue(USER_ID), user);
        }
    }

    private void loadUserCache() {
        //先清空之前缓存
        _userCache.clear();
        //查询条目数
        int count = pm.getJdbcTemplate().queryForObject("select count(0) from t_user", Integer.class);
        // 获取int类型字段位数
        int digitCount = String.valueOf(count).length();
        // 根据位数进行补0 如: 5 则 10000 返回 int类型
        int maxNum_temporary = (int) Math.pow(10, digitCount - 1);
        // TODO 临时解决启动慢问题  当前位置 maxNum_temporary 还可以再次优化 例如: 如果出现 与总数相差不大可以再次进行拆分来增加线程次数
        // 重新定义maxNum
        maxNum = maxNum_temporary;
        //计算页码数
        int i1 = count % maxNum;
        pageCount = (count / maxNum);
        if (i1 != 0) {
            pageCount = pageCount + 1;
        }
        RecordQuery recordQuery = pm.createRecordQuery();

        //进行异步分页查询,开辟多个个线程进行查询，每个线程平均一下数据量
        int ThreadNum = 30;
        boolean[] threadsName = new boolean[ThreadNum];
        //计算每个线程页码数的范围
        int pageRange = pageCount / ThreadNum;

        for (int i = 0; i < ThreadNum; i++) {
            final int j = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                Thread.currentThread().setName(j + "");

                selectForData(pageRange, j, recordQuery, threadsName);

            }, threadPoolExecutor);

        }
        //延迟返回

        while (true) {
            boolean f = true;
            for (boolean b : threadsName) {
                f = f & b;
            }
            if (f) {
//                System.out.println(_userCache.size());
                break;
            }
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

//        List<EntityRecord> userList = recordQuery.query(SystemEntities.User, null, null, null, new Pagination());
//        _userCache.clear();
//        for (EntityRecord user : userList) {
//            _userCache.put((ID) user.getFieldValue(USER_ID), user);
//        }
    }

    /**
     * @param total 页码数
     * @param i     当前线程编号
     */
    private void selectForData(int total, int i, RecordQuery recordQuery, boolean[] threads) {
        //计算码头和码尾
        int startNo = total * i + 1;
        int endNo = (i + 1) * total;
        if (i == threads.length - 1) {
            //表示最后一个线程
            endNo = pageCount;
        }

        //判断toal是否大于1000，如果大于1000，就开始分页查询
        //计算要进行几次分页
//        int pageCount = total / maxNum;
        int pageSize = maxNum;
        //如果pageCount大于0，说明要分页查询
        for (int j = startNo; j <= endNo; j++) {
            List<EntityRecord> userList = recordQuery.query(SystemEntities.User, null, null, "autoId", new Pagination(j, pageSize));
            for (EntityRecord user : userList) {

                    _userCache.put((ID) user.getFieldValue(USER_ID), user);

            }


//                System.out.println(_userCache);
        }
        //获取当前线程的名字
        String threadName = Thread.currentThread().getName();
        int i1 = Integer.parseInt(threadName);
        threads[i1] = true;


    }

    private void updateUserCacheById(ID userId) {
        String filter = String.format(" [userId] = '%s' ", userId.toString());
        EntityRecord userRecord = pm.createRecordQuery().queryOne(SystemEntities.User, filter, null, null);
        if (userRecord != null) {
            _userCache.put(userId, userRecord);
        }
    }

    private void deleteUserCacheById(ID userId) {
        _userCache.remove(userId);
    }

    public void loadDepartmentCache() {
        RecordQuery recordQuery = pm.createRecordQuery();
        List<EntityRecord> departmentList = recordQuery.query(SystemEntities.Department, null, null, "[departmentId]", null);
        _departmentCache.clear();
        for (EntityRecord department : departmentList) {
            _departmentCache.put((ID) department.getFieldValue(DEPARTMENT_ID), department);
        }
    }


    /**
     * 根据手机号登录
     *
     * @param mobilePhone
     * @return
     */
    public EntityRecord getUserByMobilePhone(String mobilePhone) {
        if (StringUtils.isBlank(mobilePhone)) {
            return null;
        }
        String filter = String.format(" [mobilePhone] = :mobilePhone AND disabled = 0 ");
        Map<String, Object> param = new HashMap<>();
        param.put("mobilePhone", mobilePhone);
        return pm.createRecordQuery().queryOne(SystemEntities.User, filter, param, null);
    }


    public void reloadCache() {

        CompletableFuture<Void> future1 = CompletableFuture.runAsync(() -> {
            loadUserCache();
        }, threadPoolExecutor);
        CompletableFuture<Void> future2 = CompletableFuture.runAsync(() -> {
            loadDepartmentCache();
        }, threadPoolExecutor);
        try {

            CompletableFuture.allOf(future1, future2).get();

            System.out.println("_userCache:" + _userCache.size());
            System.out.println("_departmentCache:" + _departmentCache.size());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }


    }

    public String getUserName(ID userId) {
        if (userId == null) {
            return null;
        }

        if (_userCache.containsKey(userId)) {
            return (String) _userCache.get(userId).getFieldValue(USER_NAME);
        }

        return null;
    }

    public ID getDepartmentIdOfUser(ID userId) {
        if (_userCache.containsKey(userId)) {
            return (ID) _userCache.get(userId).getFieldValue(DEPARTMENT_ID);
        }

        return null;
    }

    public String getDepartmentNameOfUser(ID userId) {
        ID departmentId = getDepartmentIdOfUser(userId);

        if (departmentId == null) {
            return null;
        }

        if (_departmentCache.size() <= 0) {
            loadDepartmentCache();
        }

        if (_departmentCache.containsKey(departmentId)) {
            return (String) _departmentCache.get(departmentId).getFieldValue(DEPARTMENT_NAME);
        }

        return null;
    }

    /**
     * 获取团队或角色成员
     *
     * @param id
     * @return
     */
    public List<EntityRecord> getTeamOrRoleUser(ID id) {
        List<EntityRecord> userRecords = new ArrayList<>();
        for (EntityRecord user : _userCache.values()) {
            ID[] refIds = new ID[0];
            //团队
            if (id.getEntityCode() == SystemEntityCodes.TEAM_CODE) {
                refIds = user.getFieldValue(OWNER_TEAM);
            } else if (id.getEntityCode() == SystemEntityCodes.ROLE_CODE) {
                //角色
                refIds = user.getFieldValue(ROLES);
            }
            List<ID> userList = new ArrayList<>();
            if (refIds != null) {
                userList = Arrays.asList(refIds);
            }
            if (userList.contains(id)) {
                userRecords.add(user);
            }
        }
        return userRecords;
    }

    /**
     * 用户所属团队
     *
     * @param userId
     * @return
     */
    public List<ID> getTeamIDListOfUser(ID userId) {
        EntityRecord user = _userCache.get(userId);
        ID[] userTeam = user.getFieldValue(OWNER_TEAM);
        if (userTeam == null) {
            return new ArrayList<>();
        }
        return Arrays.asList(userTeam);
    }

    public List<ID> getRoleIDListOfUser(ID userId) {
        EntityRecord user = _userCache.get(userId);
        ID[] userRoles = user.getFieldValue(ROLES);
        if (userRoles == null) {
            return new ArrayList<>();
        }

        return Arrays.asList(userRoles);
    }

    /**
     * 根据权限角色、部门获取用户列表
     *
     * @param id 权限角色id或者部门Id
     * @return 用户id列表
     */
    public Set<ID> getUserListById(ID id) {
        Set<ID> userIdSet = new HashSet<>();
        for (Map.Entry<ID, EntityRecord> entry : _userCache.entrySet()) {
            EntityRecord user = entry.getValue();
            //角色
            if (SystemEntityCodes.ROLE_CODE == id.getEntityCode()) {
                ID[] userRoles = user.getFieldValue(ROLES);
                if (userRoles != null && Arrays.asList(userRoles).contains(id)) {
                    userIdSet.add(user.id());
                }
                //部门
            } else if (SystemEntityCodes.DEPARTMENT_CODE == id.getEntityCode()) {
                ID department = user.getFieldValue(DEPARTMENT_ID);
                if (department != null && id.equals(department)) {
                    userIdSet.add(user.id());
                }
                //团队
            } else if (SystemEntityCodes.TEAM_CODE == id.getEntityCode()) {
                ID[] userTeams = user.getFieldValue(OWNER_TEAM);
                if (userTeams != null && Arrays.asList(userTeams).contains(id)) {
                    userIdSet.add(user.id());
                }
                //岗位
            } else if (SystemEntityCodes.JOB_POSITION_CODE == id.getEntityCode()) {
                ID jobPosition = user.getFieldValue(JOB_POSITION);
                if (jobPosition != null && jobPosition.equals(id)) {
                    userIdSet.add(user.id());
                }
            } else if (SystemEntityCodes.USER_CODE == id.getEntityCode()) {
                userIdSet.add(id);
            }
        }
        return userIdSet;
    }


    /**
     * 根据ID集合查询用户集合
     *
     * @param ids 用户、部门、权限、团队ID
     * @return
     */
    public List<ID> getUserListByIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        Set<ID> userIds = new HashSet<>();
        for (String id : ids) {
            ID recordId = ID.valueOf(id);
            //角色或者部门
            if (SystemEntityCodes.USER_CODE != recordId.getEntityCode()) {
                userIds.addAll(getUserListById(recordId));
            } else {
                userIds.add(recordId);
            }
        }
        return new ArrayList<>(userIds);
    }


    private ReferenceListCacheEO buildEventObject() {
        return new ReferenceListCacheEO(this, SystemEntities.User, ROLES);
    }

    private boolean checkSameUserName(String userName, ID userId) {
        for (EntityRecord userRecord : _userCache.values()) {
            String uName = (String) userRecord.getFieldValue(USER_NAME);
            if (uName.equalsIgnoreCase(userName)) {
                return !((ID) userRecord.getFieldValue(USER_ID)).equals(userId);
            }
        }

        return false;
    }

    private boolean checkSameLoginName(String loginName, ID userId) {
        for (EntityRecord userRecord : _userCache.values()) {
            String lName = (String) userRecord.getFieldValue(LOGIN_NAME);
            if (lName.equalsIgnoreCase(loginName)) {
                return !((ID) userRecord.getFieldValue(USER_ID)).equals(userId);
            }
        }

        return false;
    }

    public boolean checkSameDepartmentName(String dptName, ID dptId) {
        if (_departmentCache.size() <= 0) {
            loadDepartmentCache();
        }

        for (EntityRecord dptRecord : _departmentCache.values()) {
            String dName = (String) dptRecord.getFieldValue(DEPARTMENT_NAME);
            if (dName.equalsIgnoreCase(dptName)) {
                return !((ID) dptRecord.getFieldValue(DEPARTMENT_ID)).equals(dptId);
            }
        }

        return false;
    }

    @Transactional
    public FormQueryResult saveUser(String entityName, String recordId, Map<String, Object> dataMap) {
        ID newUserId = StringUtils.isBlank(recordId) ? null : ID.valueOf(recordId);
        String newUserName = (String) dataMap.get(USER_NAME);
        if (checkSameUserName(newUserName, newUserId)) {
            String unFieldLabel = pm.getMetadataManager().getEntity(SystemEntities.User).getField(USER_NAME).getLabel();
            throw new IllegalArgumentException("存在相同的" + unFieldLabel);
        }

        String newLoginName = (String) dataMap.get(LOGIN_NAME);
        if (checkSameLoginName(newLoginName, newUserId)) {
            String lnFieldLabel = pm.getMetadataManager().getEntity(SystemEntities.User).getField(LOGIN_NAME).getLabel();
            throw new IllegalArgumentException("存在相同的" + lnFieldLabel);
        }

        //系统管理员账号不能禁用
        if (dataMap.containsKey(DISABLED) && (boolean) dataMap.get(DISABLED) && SystemEntityCodes.ADMIN_USER_ID.equals(recordId)) {
            throw new ServiceException("系统管理账号不能被禁用");
        }

        if (newUserId != null) {
            //登录名和密码不可修改
            dataMap.remove(LOGIN_PWD);
            dataMap.remove(LOGIN_NAME);
        } else {
            dataMap.put(LOGIN_PWD, MD5Helper.md5HexForSalt((String) dataMap.get(LOGIN_PWD), (String) dataMap.get(LOGIN_NAME)));
        }

        FormQueryResult result = crudService.saveRecord(entityName, recordId, dataMap);

        //更新负责人和负责部门（用户的负责人是他自己，负责部门是他的所属部门）.
        EntityRecord formData = result.getFormData();
        ID departmentId = formData.getFieldValue(DEPARTMENT_ID);
        ID userId = formData.getFieldValue(USER_ID);
        ID ownerUser = formData.getFieldValue(CommonFields.ownerUser);
        ID ownerDepartment = formData.getFieldValue(CommonFields.ownerDepartment);
        if (!userId.equals(ownerUser) || !departmentId.equals(ownerDepartment)) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put(CommonFields.ownerUser, userId.toString());
            paramMap.put(CommonFields.ownerDepartment, departmentId.toString());
            super.saveOrUpdateRecord(entityName, userId, paramMap);
        }


        // 更新用户缓存
        updateUserCacheById(userId);
        // 更新roles字段缓存
        applicationContext.publishEvent(buildEventObject());

        return result;
    }

    @Transactional
    public Boolean deleteUser(ID userId) {
        if (SystemEntityCodes.ADMIN_USER_ID.equals(userId.getId())) {
            throw new ServiceException("系统管理员不能删除!");
        }
        if (userId.getId().equals(callerContext.getCallerId())) {
            throw new ServiceException("当前用户不能删除！");
        }
        Boolean result = crudService.delete(userId);
        if (result) {
            deleteUserCacheById(userId);
            // 更新roles字段缓存
            applicationContext.publishEvent(buildEventObject());
        }

        return result;
    }

    private List<Map<String, Object>> buildDepartmentChildNodes(ID parentDptId) {
        List<Map<String, Object>> childrenList = new ArrayList<>();
        for (EntityRecord dptRecord : _departmentCache.values()) {
            ID curParentDptId = (ID) dptRecord.getFieldValue(PARENT_DEPARTMENT_ID);
            ID curDptId = (ID) dptRecord.getFieldValue(DEPARTMENT_ID);
            if (parentDptId.equals(curParentDptId)) {
                Map<String, Object> nodeTree = new TreeMap<>();
                nodeTree.put("id", curDptId.toString());
                nodeTree.put("label", dptRecord.getFieldValue(DEPARTMENT_NAME));
                nodeTree.put("children", buildDepartmentChildNodes(curDptId));
                nodeTree.put("dingDepartmentId", dptRecord.getFieldValue(DING_DEPARTMENT_ID));
                nodeTree.put("wxWorkDepartmentId", dptRecord.getFieldValue(WX_WORK_DEPARTMENT_ID));
                childrenList.add(nodeTree);
            }
        }

        return childrenList;
    }

    public List<Map<String, Object>> buildDepartmentTree(Boolean... forceUpdate) {
        Boolean updateFlag = false;
        updateFlag = (forceUpdate != null) && (forceUpdate.length > 0) && forceUpdate[0];
        if ((_departmentCache.isEmpty()) || updateFlag) {
            loadDepartmentCache();
        }

        //整理部门数据为map
        Map<ID, Map<String, Object>> departments = new LinkedHashMap<>();
        List<EntityRecord> departmentList = _departmentCache.keySet().stream().map(_departmentCache::get)
                .sorted(Comparator.comparing((EntityRecord entityRecord) -> entityRecord.getFieldValue("displayOrder") == null ? 0 : entityRecord.getFieldValue("displayOrder")).reversed()).collect(Collectors.toList());
        departmentList.forEach(dep -> {
            Map<String, Object> departmentMap = new HashMap<>();
            departmentMap.put("id", dep.id().toString());
            departmentMap.put("label", dep.getFieldValue(DEPARTMENT_NAME));
            departmentMap.put("parentId", dep.getFieldValue(PARENT_DEPARTMENT_ID));
            departmentMap.put("dingDepartmentId", dep.getFieldValue(DING_DEPARTMENT_ID));
            departmentMap.put("children", new ArrayList<>());
            departments.put(dep.id(), departmentMap);
        });

        //整理层级关系
        departments.keySet().forEach(key -> {
            Map<String, Object> dep = departments.get(key);
            if (dep.get("parentId") != null) {
                Map<String, Object> parentMap = departments.get((ID) dep.get("parentId"));
                if (parentMap != null) {
                    ((List) parentMap.get("children")).add(dep);
                }
            }
        });


        List<Map<String, Object>> resultList = new ArrayList<>();
        departments.keySet().forEach(key -> {
            Map<String, Object> dep = departments.get(key);
            if (dep.get("parentId") == null) {
                resultList.add(dep);
            }
        });

        return resultList;
    }

    public ID getParentDepartmentId(ID dptId) {
        if (dptId == null) {
            return null;
        }

        if (_departmentCache.size() <= 0) {
            loadDepartmentCache();
        }

        if (!_departmentCache.containsKey(dptId)) {
            return null;
        }

        return (ID) _departmentCache.get(dptId).getFieldValue(PARENT_DEPARTMENT_ID);
    }

    /* 获取所有子级节点Id，包含本身 */
    public Set<ID> getChildrenDepartmentIdList(ID dptId) {
        Set<ID> resultSet = new LinkedHashSet<>();
        if (dptId == null) {
            return resultSet;
        }

        resultSet.add(dptId);  //包含自己
        for (EntityRecord dptRecord : _departmentCache.values()) {
            ID parentId = (ID) dptRecord.getFieldValue(PARENT_DEPARTMENT_ID);
            ID curDptId = (ID) dptRecord.getFieldValue(DEPARTMENT_ID);
            if (dptId.equals(parentId)) {
                resultSet.add(curDptId);
                resultSet.addAll(getChildrenDepartmentIdList(curDptId));
            }
        }

        return resultSet;
    }

    /* 获取所有父级节点Id，包含本身 */
    public Set<ID> getParentDepartmentIdList(ID dptId) {
        Set<ID> resultSet = new LinkedHashSet<>();
        if (dptId == null) {
            return resultSet;
        }

        resultSet.add(dptId);  //包含自己
        for (EntityRecord dptRecord : _departmentCache.values()) {
            ID curDptId = (ID) dptRecord.getFieldValue(DEPARTMENT_ID);
            ID parentId = (ID) dptRecord.getFieldValue(PARENT_DEPARTMENT_ID);
            if (curDptId.equals(dptId) && (parentId != null)) {
                resultSet.add(parentId);
                resultSet.addAll(getParentDepartmentIdList(parentId));
            }
        }

        return resultSet;
    }

    @Transactional
    public List<EntityRecord> listUser(String search, String filterSql) {
        String filter = String.format(" [disabled]=0 and [userName] like '%%%s%%' ", StringUtils.isNotBlank(search) ? search : "");
        filter = FilterHelper.joinFilters(FilterHelper.AND, filter, filterSql);
        return crudService.queryListRecord(SystemEntities.User, filter, null, null, null, USER_ID, USER_NAME);
    }


    /**
     * 用户管理 重置用户密码
     *
     * @param userId
     * @param password
     */
    @Transactional
    public void resetPassword(ID userId, String password) {
        EntityRecord entityRecord = queryRecordById(userId, CommonFields.ownerUser, CommonFields.ownerDepartment, LOGIN_NAME);
        if (!callerContext.checkUpdateRight(entityRecord)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        String loginName = entityRecord.getFieldValue(LOGIN_NAME);
        entityRecord.setFieldValue(LOGIN_PWD, MD5Helper.md5HexForSalt(password, loginName));
        super.saveOrUpdateRecord(userId, entityRecord);
    }


    /**
     * 修改登录用户信息
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @Transactional
    public ID updateLoginUser(ID recordId, Map<String, Object> dataMap) {
        //用户只能修改 开放用户字段
        String[] openFields = {USER_NAME, "mobilePhone", "email", "avatar"};
        List<Object> openFieldList = Arrays.asList(openFields);

        EntityRecord user = super.queryRecordById(recordId, openFields);

        EntityRecord entityRecord = pm.newRecord(String.valueOf(pm.getMetadataManager().getEntity(recordId.getEntityCode()).getName()));
        dataMap.keySet().stream().filter(key -> openFieldList.contains(key)).collect(Collectors.toList()).forEach(key -> {
            entityRecord.setFieldValue(key, dataMap.get(key));
        });
        ID id = super.saveOrUpdateRecord(ID.valueOf(recordId), entityRecord);

        Map<String, Object> updateMap = EntityHelper.getUpdateMap(entityRecord.getEntity(), entityRecord.getValuesMap(), user.getValuesMap());
        //历史记录
        revisionHistoryService.recordHistory(recordId, RevisionHistoryService.REVISION_TYPE_UPDATE, user.getValuesMap(), updateMap);

        // 更新用户缓存
        updateUserCacheById(recordId);
        return id;
    }

    /**
     * 查询团队或者角色成员
     *
     * @return
     */
    public List<UserInfoVO> teamOrRoleUsers(ID id) {
        List<EntityRecord> roleUser = getTeamOrRoleUser(id);
        List<UserInfoVO> userInfoVOS = new ArrayList<>();
        for (EntityRecord user : roleUser) {
            UserInfoVO userInfoVO = new UserInfoVO();
            ID userId = user.id();
            userInfoVO.setUserId(userId);
            userInfoVO.setDepartmentName(getDepartmentNameOfUser(userId));
            userInfoVO.setUserName(getUserName(userId));
            userInfoVO.setUserName(user.getName());
            userInfoVO.setTeamIds(getTeamIDListOfUser(userId));
            userInfoVO.setRoleIds(getRoleIDListOfUser(userId));
            userInfoVOS.add(userInfoVO);
        }
        return userInfoVOS;
    }


    /**
     * 给团队批量添加用户
     *
     * @return
     */
    @Transactional
    public void addUsersOfTeam(ReferenceList referenceList) {
        EntityRecord entityRecord = super.queryRecordById(referenceList.getId());
        if (!callerContext.checkUpdateRight(entityRecord)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        List<String> idList = referenceList.getIdNameList().stream().map(nodeRole -> nodeRole.getId().getId()).collect(Collectors.toList());
        //查询人员信息
        List<ID> userListByIds = getUserListByIds(idList);
        for (ID userListById : userListByIds) {
            updateTeamOrRoleUser(referenceList.getId(), userListById, true);
            updateUserCacheById(userListById);
        }
        reloadCache();
    }

    /**
     * 给角色批量添加用户
     *
     * @return
     */
    @Transactional
    @SystemRight(SystemRightEnum.BATCH_UPDATE_USER_ROLE)
    public void addUsersOfRole(ReferenceList referenceList) {
        List<String> idList = referenceList.getIdNameList().stream().map(nodeRole -> nodeRole.getId().getId()).collect(Collectors.toList());
        //查询人员信息
        List<ID> userListByIds = getUserListByIds(idList);
        for (ID userListById : userListByIds) {
            updateTeamOrRoleUser(referenceList.getId(), userListById, true);
            updateUserCacheById(userListById);
        }
        reloadCache();
    }

    /**
     * 用户批量添加角色
     *
     * @param
     */
    @Transactional
    public void addRolesOfUser(ReferenceList referenceList) {
        EntityRecord entityRecord = super.queryRecordById(referenceList.getId());
        if (!callerContext.checkUpdateRight(entityRecord)) {
            throw new ServiceException("当前登录用户没有权限！");
        }
        //角色集合
        ID[] oldIds = entityRecord.getFieldValue(ROLES);
        Set<ID> newIds = referenceList.getIdNameList().stream().map(IDName::getId).collect(Collectors.toSet());
        if (oldIds != null && oldIds.length > 0) {
            newIds.addAll(Arrays.asList(oldIds));
        }
        entityRecord.setFieldValue(ROLES, newIds.toArray(new ID[]{}));
        super.saveOrUpdateRecord(entityRecord.id(), entityRecord);
        updateUserCacheById(referenceList.getId());
    }

    /**
     * 删除团队或角色成员
     *
     * @return
     */
    @Transactional
    public void delTeamOrRoleUser(ID id, ID userId) {
        EntityRecord user = super.queryRecordById(userId);
        if (id.getEntityCode() == SystemEntityCodes.ROLE_CODE) {
            if (!callerContext.checkSystemRight(SystemRightEnum.BATCH_UPDATE_USER_ROLE)
                    && !callerContext.checkUpdateRight(user)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        } else if (id.getEntityCode() == SystemEntityCodes.TEAM_CODE) {
            EntityRecord team = super.queryRecordById(id);
            if (!callerContext.checkUpdateRight(team)
                    && !callerContext.checkUpdateRight(user)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        } else {
            throw new ServiceException("参数错误！");
        }
        updateTeamOrRoleUser(id, userId, false);
        updateUserCacheById(userId);
    }

    /**
     * 修改用户的团队或者角色
     */
    @Transactional
    public void updateTeamOrRoleUser(ID id, ID userId, boolean add) {
        EntityRecord userRecord = queryRecordById(userId);
        // 原先团队
        ID[] oldIds = new ID[0];
        String updateKey = null;
        int entityCode = id.getEntityCode();
        if (SystemEntityCodes.TEAM_CODE == entityCode) {
            oldIds = userRecord.getFieldValue(OWNER_TEAM);
            updateKey = OWNER_TEAM;
        } else if (SystemEntityCodes.ROLE_CODE == entityCode) {
            if (SystemEntityCodes.ADMIN_USER_ID.equals(userId.getId())) {
                throw new ServiceException("系统管理员不能修改！");
            }
            oldIds = userRecord.getFieldValue(ROLES);
            updateKey = ROLES;
        }
        Set<ID> oldIdList = new HashSet<>();
        if (oldIds != null) {
            oldIdList = new HashSet<>(Arrays.asList(oldIds));
        }

        //添加
        if (add) {
            oldIdList.add(id);
            //删除
        } else {
            oldIdList.remove(id);
        }

        if (StrUtil.isNotBlank(updateKey)) {
            userRecord.setFieldValue(updateKey, oldIdList.toArray(new ID[0]));
            updateRecord(userRecord);
        }
    }

    /**
     * 获取用户角色
     *
     * @return
     */
    public List<Map<String, Object>> getUserRole(ID userId) {
        List<ID> listOfUser = getRoleIDListOfUser(userId);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (ID roleId : listOfUser) {
            EntityRecord entityRecord = queryRecordById(roleId, "roleId", "roleName", "description");
            if (entityRecord != null) {
                resultList.add(entityRecord.getValuesMap());
            }
        }
        return resultList;
    }


    /**
     * 保存登录日志
     *
     * @param userId
     * @param request
     */
    public void saveLoginLog(String userId, HttpServletRequest request) {
        // 登录账号 登录ip 登录浏览器
        String userAgentString = ServletUtil.getHeader(request, "User-Agent", "UTF-8");
        UserAgent userAgent = UserAgentUtil.parse(userAgentString);
        String sessionId = request.getSession().getId();
        EntityRecord entityRecord = pm.newRecord(SystemEntities.LoginLog);
        entityRecord.setFieldValue("loginUser", userId);
        entityRecord.setFieldValue("sessionId", sessionId);
        entityRecord.setFieldValue("ip", ServletUtil.getClientIP(request));
        entityRecord.setFieldValue("browserName", userAgent.getBrowser().getName());
        entityRecord.setFieldValue("logout", false);
        saveOrUpdateRecord(null, entityRecord);
    }

    /**
     * 处理用户会话
     */
    public void handleUserSession(HttpServletRequest request, String userId) {
        callerContext.setCallerId(userId);

        HttpSession session = request.getSession(false);
        if (session != null) {
            updateLoginLog(session.getId(), "登录挤出");
            request.changeSessionId();
        } else {
            session = request.getSession(true);
        }

        session.setAttribute(SessionNames.LoginUserId, userId);
//        SessionIPChecker.addSessionIdIP(request, session.getId());
        //是否单点登录（指的是同一个账号不能再多个环境同时登录，非CAS）
        Boolean singleLoginSwitch = systemService.getSystemSetting().getSingleLoginSwitch();
        SessionFingerprint.addFingerprint(request, singleLoginSwitch != null && singleLoginSwitch);

        // 保存登录日志
        saveLoginLog(userId, request);

        //用户绑定钉钉ID
        String dingTalkUserId = (String) request.getSession().getAttribute(SessionNames.DingTalkUserId);
        if (StrUtil.isNotBlank(dingTalkUserId)) {
            EntityRecord userRecord = newRecord(SystemEntities.User);
            userRecord.setFieldValue(SessionNames.DingTalkUserId, dingTalkUserId);
            crudService.saveOrUpdateRecord(ID.valueOf(userId), userRecord);
        }

        //用户绑定企业微信ID
        String wxWorkUserId = (String) request.getSession().getAttribute(SessionNames.WxWorkUserId);
        if (StrUtil.isNotBlank(wxWorkUserId)) {
            EntityRecord userRecord = newRecord(SystemEntities.User);
            userRecord.setFieldValue(SessionNames.WxWorkUserId, wxWorkUserId);
            crudService.saveOrUpdateRecord(ID.valueOf(userId), userRecord);
        }
    }

    /**
     * 修改登出信息
     *
     * @param sessionId
     * @param logoutType
     */
    public void updateLoginLog(String sessionId, String logoutType) {
        EntityRecord entityRecord = super.queryOneRecord(SystemEntities.LoginLog, String.format("sessionId = '%s'", sessionId), null, null, "loginLogId");
        if (entityRecord != null) {
            entityRecord.setFieldValue("logout", true);
            entityRecord.setFieldValue("logoutType", logoutType);
            entityRecord.setFieldValue("logoutTime", new Date());
            entityRecord.setFieldValue(CommonFields.modifiedOn, new Date());
            entityRecord.setFieldValue(CommonFields.modifiedBy, SystemEntityCodes.ADMIN_USER_ID);
            pm.update(entityRecord);
        }
    }

    /**
     * 获取登录用户信息
     *
     * @return
     */
    public EntityRecord getLoginUser(String loginName, String password) {
        String filter = String.format(" %s = :loginName and %s = :pwd", LOGIN_NAME, LOGIN_PWD);
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("loginName", loginName);
        paramMap.put("pwd", MD5Helper.md5HexForSalt(password, loginName));

        EntityRecord entityRecord = crudService.queryOneRecord(SystemEntities.User, filter, paramMap, null, USER_ID, USER_NAME, DISABLED, DEPARTMENT_ID, JOB_TITLE, MOBILE_PHONE, EMAIL, OWNER_TEAM);
        if (ObjectUtil.isNotNull(entityRecord)) {
            Boolean disable = entityRecord.getFieldValue(DISABLED);
            if (disable) {
                throw new ServiceException("账号已被禁用，请联系管理员！");
            }
            return entityRecord;
        }
        return null;
    }

    /**
     * 获取登录用户信息_警号
     *
     * @return
     */
    public EntityRecord getLoginUser_JH(String loginName_JH, String password) {
        String loginName = "";
        List<EntityRecord> userDetails = crudService.queryListRecord("User_details", String.format(" police_number = '%s' ", loginName_JH), null, null, null);
        if (ObjectUtil.isNotEmpty(userDetails)) {
            if (userDetails.size() > 1) {
                throw new ServiceException("警号重复，不可使用警号进行登录！");
            }
            ID user_id = userDetails.get(0).getFieldValue("user_id");
            if (ObjectUtil.isNotEmpty(user_id)) {
                EntityRecord user = crudService.queryRecordById(user_id);
                loginName = user.getFieldValue("loginName");
            }
        }
        if (ObjectUtil.isNotEmpty(loginName)) {
            String filter = String.format(" %s = :loginName and %s = :pwd", LOGIN_NAME, LOGIN_PWD);
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("loginName", loginName);
            paramMap.put("pwd", MD5Helper.md5HexForSalt(password, loginName));

            EntityRecord entityRecord = crudService.queryOneRecord(SystemEntities.User, filter, paramMap, null, USER_ID, USER_NAME, DISABLED, DEPARTMENT_ID, JOB_TITLE, MOBILE_PHONE, EMAIL, OWNER_TEAM);
            if (ObjectUtil.isNotEmpty(entityRecord)) {
                Boolean disable = entityRecord.getFieldValue(DISABLED);
                if (disable) {
                    throw new ServiceException("账号已被禁用，请联系管理员！");
                }
                return entityRecord;
            }
        }
        return null;
    }


    /**
     * 解密密码
     * @param password
     * @return
     */
    public String decryptPassword(String password) {
        if (StringUtils.isBlank(password)) {
            throw new ServiceException("当前密码为空！");
        }
        String decrypt = RsaHelper.decrypt(password);
        if (StringUtils.isBlank(decrypt)) {
            throw new ServiceException("当前密码错误1！");
        }
        JSONObject jsonObject = JSON.parseObject(decrypt);
        String loginToken = jsonObject.getString("loginToken");
        password = jsonObject.getString("password");
        if (StringUtils.isBlank(loginToken) || StringUtils.isBlank(password)) {
            throw new ServiceException("当前密码错误！");
        }
        String key = RedisKeyEnum.TMP_CACHE.getKey(loginToken);
        if (redisUtil.get(key) == null) {
            throw new ServiceException("缓存密码为空！");
        }
        redisUtil.remove(key);
        return password;
    }

    /**
     * 获取部门负责人
     *
     * @param id 部门ID、用户ID
     * @return
     */
    public ID getDepartmentOwnerUser(ID id) {
        if (id == null) {
            return null;
        }
        if (_departmentCache.isEmpty()) {
            loadDepartmentCache();
        }
        ID ownerDepartment = null;
        if (id.getEntityCode() == SystemEntityCodes.USER_CODE) {
            EntityRecord userById = getUserById(id);
            ownerDepartment = userById.getFieldValue("departmentId");
        } else if (id.getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE) {
            ownerDepartment = id;
        }
        EntityRecord entityRecord = _departmentCache.get(ownerDepartment);

        // 返回负责人ID
        return entityRecord != null ? entityRecord.getFieldValue(DPT_OWNER_USER) : null;
    }

    /**
     * 获取指定层级的部门负责人
     * @param id
     * @param level
     * @return
     */
    public ID getDeptOwnerUserByLevel(ID id, int level) {
        if (id == null) {
            return null;
        }

        ID department;
        if (id.getEntityCode() == SystemEntityCodes.USER_CODE) {
            EntityRecord userById = getUserById(id);
            department = userById.getFieldValue("departmentId");
        } else if (id.getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE) {
            department = id;
        } else {
            return null;
        }

        if (_departmentCache.isEmpty()) {
            loadDepartmentCache();
        }

        EntityRecord departmentRecord = getDepartmentByLevel(department, level);
        if (departmentRecord != null) {
            return departmentRecord.getFieldValue(DPT_OWNER_USER);
        }
        return null;
    }

    /**
     * 获取指定层级的部门
     *
     * @param deptId 部门ID
     * @param level  层级
     * @return
     */
    private EntityRecord getDepartmentByLevel(ID deptId, int level) {
        EntityRecord entityRecord = _departmentCache.get(deptId);
        if (entityRecord != null && (level <= 0 || entityRecord.id().getId() == SystemEntityCodes.ROOT_DEPARTMENT_ID)) {
            return entityRecord;
        }

        ID parentDepartmentId = entityRecord.getFieldValue(PARENT_DEPARTMENT_ID);

        if (parentDepartmentId != null) {
            return getDepartmentByLevel(parentDepartmentId, level - 1);
        }

        return null;
    }

    /**
     * 获取登录token
     * 非管理员账号只能获取自己的登录token
     * 管理员账号可以获取指定用户的登录token
     * @param userId 用户Id
     * @return
     */
    public String getLoginToken(String userId){
        if(StringUtils.isBlank(userId)){
            userId = callerContext.getCallerId();
        }else{
            //非管理员账号只能获取自己的登录token
            boolean isAdmin = callerContext.checkSystemRight(SystemRightEnum.ADMIN_ROLE);
            if (!isAdmin) {
                userId = callerContext.getCallerId();
            }
        }
        EntityRecord user = getUserById(ID.valueOf(userId));
        if(user == null){
            throw new ServiceException("指定用户不存在");
        }
        Boolean disabled = user.getFieldValue("disabled");
        if (disabled == null || disabled) {
            throw new ServiceException("指定用户被禁用");
        }
        String loginToken = UUID.randomUUID().toString();
        redisUtil.set(RedisKeyEnum.LOGIN_TOKEN.getKey(loginToken), userId, 300L);
        return loginToken;
    }

    /**
     * 检测请求头里是否有loginToken，检测到自动进行登录
     * @param request
     */
    public void tokenLogin(HttpServletRequest request){
        String bearerToken = request.getHeader("loginToken");
        if(StringUtils.isBlank(bearerToken)){
            return;
        }
        String loginToken = bearerToken.replace("Bearer ","");
        if (StringUtils.isNotBlank(loginToken)) {
            String loginTokenKey = RedisKeyEnum.LOGIN_TOKEN.getKey(loginToken);
            String userId = redisUtil.get(loginTokenKey);
            if(StringUtils.isNotBlank(userId)){
                handleUserSession(request,userId);
                redisUtil.remove(loginTokenKey);
            }
        }

    }


    /**
     * 根据openId获取用户
     * @param openid
     * @return
     */
    public EntityRecord queryUserByOpenId(String openid) {
        Map<String, Object> params = new HashMap<>();
        params.put("openid", openid);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.User, " wechatOpenId = :openid ", params, null, null);
        if (entityRecords == null || entityRecords.isEmpty()) {
            return null;
        }
        return entityRecords.get(0);
    }

    /**
     * 绑定用户和openid
     * @param userId
     * @param wechatOpenId
     */
    @Transactional
    public void updateUserOpenId(ID userId, String wechatOpenId) {
        Map<String, Object> params = new HashMap<>();
        params.put("wechatOpenId", null);
        pm.batchUpdate(SystemEntities.User,params,String.format(" %s = '%s' ", DbHelper.getQuotedIdentifier("wechatOpenId"),wechatOpenId));

        EntityRecord record = super.newRecord(SystemEntities.User);
        record.setFieldValue("wechatOpenId",wechatOpenId);
        super.saveOrUpdateRecord(userId,record);
    }

    /**
     * 清除用户和openid
     * @param userId
     */
    @Transactional
    public void clearUserOpenId(ID userId) {
        EntityRecord record = super.newRecord(SystemEntities.User);
        record.setFieldValue("wechatOpenId",null);
        super.saveOrUpdateRecord(userId,record);
    }


    /***********************************自 定 义***********************************/

    /* 根据部门ID获取指定的角色(向上寻找-按照部门层级寻找,上级找到该角色则再往上就不需要了) */
    public List<ID> getParentDepartmentRoleUserIdList(ID dptId, NodeRole nodeRole) {
        List<ID> userIds = new ArrayList<>();
        if (dptId == null) {
            return userIds;
        }
        // 获取角色ID
        ID roleId = nodeRole.getId();
        // 获取角色Code
        int nodeRole_entityCode = roleId.getEntityCode();
        // 获取部门Code
        int dptId_entityCode = dptId.getEntityCode();
        // 处理用户缓存
        for (Map.Entry<ID, EntityRecord> entry : _userCache.entrySet()) {
//            if(ObjectUtil.isNotEmpty(userIds)){
//                break;
//            }
            EntityRecord user = entry.getValue();
            // 角色 && 部门
            if (SystemEntityCodes.ROLE_CODE == nodeRole_entityCode && SystemEntityCodes.DEPARTMENT_CODE == dptId_entityCode) {
                ID[] userRoles = user.getFieldValue(ROLES);
                ID department = user.getFieldValue(DEPARTMENT_ID);
                if ((userRoles != null && Arrays.asList(userRoles).contains(roleId)) && (department != null && dptId.equals(department)) ) {
                    userIds.add(user.id());
                }
            }
        }
        if(ObjectUtil.isEmpty(userIds)){
            // 获取当前部门上级ID
            ID parentDepartmentId = getParentDepartmentId(dptId);
            userIds.addAll(getParentDepartmentRoleUserIdList(parentDepartmentId,nodeRole));
        }
        return userIds;
    }


    /*-----------------------------------------------用户统一修改密码----------------------------------------------------*/
    @Transactional
    public Boolean batchPasswordModification(Map<String,Object> data){
        List<Map<String,Object>> selectedUsers = (ArrayList<Map<String,Object>>)data.get("selectedUsers");//用户id
        String selectedPasswordMode = String.valueOf(data.get("selectedPasswordMode"));//修改密码方式
        if (selectedPasswordMode.equals("custom")){//自定义密码
            String customPassword = String.valueOf(data.get("customPassword"));//自定义密码
            if (StringUtils.isBlank(customPassword)){
                return false;
            }
            //批量修改密码
            for (Map<String,Object> selectedUser : selectedUsers) {
                String userId =String.valueOf( selectedUser.get("userId"));
                if (userId.equals("0000021-00000000000000000000000000000001"))continue;
                EntityRecord entityRecord=crudService.newRecord(SystemEntities.User);
                entityRecord.setFieldValue("userId", userId);
                entityRecord.setFieldValue("loginPwd", MD5Helper.md5HexForSalt(customPassword,(String) selectedUser.get("loginName")));
                crudService.updateRecord(entityRecord);
                updateUserCacheById(ID.valueOf(userId));//更新缓存
            }
        }else if (selectedPasswordMode.equals("idcard")){//身份证后六位
            String userIds = selectedUsers.stream()
                    .map(user -> "'"+user.get("userId")+"'")
                    .collect(Collectors.joining(","));
            List<Map<String, Object>> entityRecords = crudService.queryListBySql(queryDecryptTheLoginNameSql(userIds));
            for (Map<String,Object> entityRecord : entityRecords) {
                //修改密码 先验证身份证号格式
                String userId =String.valueOf(entityRecord.get("userid"));//用户id
                String identityCard = String.valueOf(entityRecord.get("c_identity_card"));//身份证号
                String loginName =String.valueOf(entityRecord.get("loginname"));//登录名
                String loginPwd = String.valueOf(entityRecord.get("loginpwd"));//登录密码

                //判断身份证格式 && IDCardValidatorUtil.validate(identityCard)
                if (StringUtils.isNotBlank(identityCard)){
                    String lastSixIdentityCard = identityCard.substring(identityCard.length() - 6);
                    //判断当前用户的密码是否已经是身份证的后六位
                    String newPass = MD5Helper.md5HexForSalt(lastSixIdentityCard, loginName);
                    if (newPass.equals(loginPwd)) continue;
                    EntityRecord userRecord=crudService.newRecord(SystemEntities.User);
                    userRecord.setFieldValue("userId", userId);
                    userRecord.setFieldValue("loginPwd", newPass);
                    crudService.updateRecord(userRecord);
                    updateUserCacheById(ID.valueOf(userId));//更新缓存
                }
            }
        }else{
            return false;
        }
        return true;
    }

    /**
     * 通过部门id查询该关联单位下所有的用户详情id
     * @param departmentId
     * @return
     */
    public List<String> queryUserDetailsByDepartmentId(String departmentId){
        String sql=String.format("select  user_detailsid from t_user_details as details\n" +
                "inner join t_unit as unit \n" +
                "on details.c_unit_id=unit.unitid\n" +
                "and unit.isdeleted=0 and unit.c_dept_id='%s'\n" +
                "where details.isdeleted=0", departmentId);
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList.stream().map(item->String.valueOf(item.get("user_detailsid")))
                .collect(Collectors.toList());
    }

    /**
     * 查询需要重置密码的用户
     * @param userIds
     * @return
     */
    private String queryDecryptTheLoginNameSql(String userIds){
        String filter="";
        if (StringUtils.isNotBlank(userIds)){
            filter=String.format(" and  user1.userid in (%s)",userIds);
        }
        return "select user1.userid,user1.loginName,user1.loginPwd,details.c_identity_card  from t_user as user1 \n" +
                "inner join t_user_details as details\n" +
                "on details.c_user_id=user1.userid \n" +
                "where user1.userid!='0000021-00000000000000000000000000000001' "+filter;
    }













}
