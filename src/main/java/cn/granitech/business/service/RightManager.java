package cn.granitech.business.service;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2021/2/24 13:53
 * @Version: 1.0
 */

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.constant.EntityQueryAuthorityConstant;
import cn.granitech.web.enumration.EntityRightEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限管理Service类
 */

@Service
public class RightManager {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    CallerContext callerContext;

    @Resource
    RoleService roleService;

    @Resource
    DepartmentService departmentService;

    @Resource
    UserService userService;

    @Resource
    PersistenceManager pm;

    @Resource
    private CustomSystemService customSystemService;


    private Map<String, Object> getRightValueMap() throws JsonProcessingException {
        ID callerId = ID.valueOf(callerContext.getCallerId());
        return roleService.getRightMapOfUser(callerId);
    }

    public Boolean getFunctionRight(SystemRightEnum role) {
        try {
            Map<String, Object> rightValueMap = getRightValueMap();
            String roleCode = role.getCode();
            if (!rightValueMap.containsKey(roleCode))
                return false;
            return (Boolean) rightValueMap.get(roleCode);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Boolean getFunctionRight(String roleCode) {
        try {
            Map<String, Object> rightValueMap = getRightValueMap();
            if (!rightValueMap.containsKey(roleCode))
                return false;
            return (Boolean) rightValueMap.get(roleCode);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Integer getEntityRight(String mapKey) throws JsonProcessingException {
        Map<String, Object> rightValueMap = getRightValueMap();
        if (!rightValueMap.containsKey(mapKey))
            return 0;

        return (Integer) rightValueMap.get(mapKey);
    }

    /**
     * 校验实体权限
     *
     * @param entityRecord
     * @param entityRightEnum
     * @return
     */
    public boolean checkEntityRight(EntityRecord entityRecord, EntityRightEnum entityRightEnum) {
        try {
            Entity entity = entityRecord.getEntity();
            Integer entityCode = entity.getEntityCode();

            if (SystemEntities.isInternalEntity(entity.getName())) {
                return false;
            }

            ID ownerUser = null;
            ID ownerDepartment = null;
            Integer entityRight;
            //明细实体校验其主实体权限
            if (entity.isDetailEntityFlag()) {

                if(entity.getMainEntity().getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE){
                    //部门使用自己的id判断权限
                    ownerDepartment = entityRecord.getFieldValue(entity.getMainDetailField().getName());
                }else if (entity.getMainEntity().isAuthorizable() && entityRightEnum != EntityRightEnum.create) {
                    QuerySchema querySchema = new QuerySchema();
                    querySchema.setMainEntity(entity.getName());
                    querySchema.setFilter(String.format("%s = '%s'", entity.getIdField().getName(), entityRecord.getFieldValue(entity.getIdField().getName())));
                    querySchema.setSelectFields(String.format("%s.ownerUser,%s.ownerDepartment"
                            , entity.getMainDetailField().getName(), entity.getMainDetailField().getName()));
                    List<Map<String, Object>> detailList = pm.createDataQuery().query(querySchema, new Pagination(1, 1));
                    if (detailList == null || detailList.size() == 0) {
                        return false;
                    }
                    ownerUser = ((IDName) detailList.get(0).get(String.format("%s.ownerUser", entity.getMainDetailField().getName()))).getId();
                    ownerDepartment = ((IDName) detailList.get(0).get(String.format("%s.ownerDepartment", entity.getMainDetailField().getName()))).getId();
                }

                entityRight = getEntityRight(entity.getMainEntity(),getEntityRight(entityRightEnum.getCode(entity.getMainEntity().getEntityCode())));
            }else{
                if(entity.getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE){
                    //部门使用自己的id判断权限
                    ownerDepartment = entityRecord.getFieldValue(entity.getIdField().getName());
                }else if (entity.isAuthorizable() && entityRightEnum != EntityRightEnum.create) {
                    ownerUser = entityRecord.getFieldValue(CommonFields.ownerUser);
                    ownerDepartment = entityRecord.getFieldValue(CommonFields.ownerDepartment);
                }
                entityRight = getEntityRight(entity,getEntityRight(entityRightEnum.getCode(entityCode)));
            }


            if (entityRight == null || entityRight == 0) {
                return false;
            } else if (entityRight == 10) {
                return callerContext.getCallerId().equals(ownerUser.getId());
            } else if (entityRight == 20) {
                return callerContext.getDepartmentId().equals(ownerDepartment.getId());
            } else if (entityRight == 30) {
                if (callerContext.getDepartmentId().equals(ownerDepartment.getId())) {
                    return true;
                }
                List<String> childrenDepartment = departmentService.getChildrenDepartment(callerContext.getDepartmentId());
                return childrenDepartment != null && childrenDepartment.contains(ownerDepartment.getId());
            } else if (entityRight == 40) {
                if (callerContext.getDepartmentId().equals(ownerDepartment.getId())) {
                    return true;
                }
                ID parentDepartmentId = userService.getParentDepartmentId(callerContext.getDepartmentID());
                String parentId = parentDepartmentId == null ? callerContext.getDepartmentId() : parentDepartmentId.getId();
                List<String> childrenDepartment = departmentService.getChildrenDepartment(parentId);
                return childrenDepartment != null && childrenDepartment.contains(ownerDepartment.getId());
            } else if (entityRight == 50) {
                return true;
            }
        } catch (Exception e) {
            log.error("权限逻辑异常",e);
        }
        return false;
    }


  /*  *//**
     * 获取实体的权限过滤sql
     *
     * @param entityCode
     * @return
     *//*
    public String getReadRightFilter(int entityCode) {
        StringBuffer filter = new StringBuffer();
        try {
            Entity entity = pm.getMetadataManager().getEntity(entityCode);

            //内部实体不允许通用查询
            if (SystemEntities.isInternalEntity(entity.getName())) {
                return String.valueOf(false);
            }

            String mainField = "";
            //明细实体使用所属实体的权限
            if (entity.isDetailEntityFlag()) {
                mainField = entity.getMainDetailField().getName() + ".";
                entity = entity.getMainEntity();
            }

            Integer entityRight = getEntityRight(EntityRightEnum.query.getCode(entity.getEntityCode()));

            entityRight = getEntityRight(entity,entityRight);

            if (entityRight == null || entityRight == 0) {//无权限
                filter.append(false);
            } else if (entityRight == 10) {//本人
                filter.append(mainField).append("ownerUser = '").append(callerContext.getCallerId()).append("'");
            } else if (entityRight == 20) {//本部门
                filter.append(mainField).append(getDepartmentFieldName(entity)).append(" = '").append(callerContext.getDepartmentId()).append("'");
            } else if (entityRight == 30) {//部门及以下
                List<String> childrenDepartment = departmentService.getChildrenDepartment(callerContext.getDepartmentId());
                filter.append(mainField).append(getDepartmentFieldName(entity)).append(" in ('").append(String.join("','", childrenDepartment)).append("')");
            } else if (entityRight == 40) {//上级部门及以下
                ID parentDepartmentId = userService.getParentDepartmentId(callerContext.getDepartmentID());
                String parentId = parentDepartmentId == null ? callerContext.getDepartmentId() : parentDepartmentId.getId();
                List<String> childrenDepartment = departmentService.getChildrenDepartment(parentId);
                filter.append(mainField).append(getDepartmentFieldName(entity)).append(" in ('").append(String.join("','", childrenDepartment)).append("')");
            } else if (entityRight == 50) {//全部
                filter.append(true);
            } else {
                //未知的权限代码统一视为无权限
                filter.append(false);
            }
        } catch (Exception e) {
            filter.append(false);
            log.error("权限逻辑异常",e);
        }

        return filter.toString();
    }
*/

    /**
     * 获取权限数据湖Id
     * @param isUnit
     * @param unitIds
     * @param departmentIds
     * @return
     */
    private String obtainAuthorityDataId(Boolean isUnit,String unitIds,String departmentIds){
        if (isUnit){
            return unitIds;
        }
        return departmentIds;
    }
    /**
     * 获取实体的权限过滤sql 添加自定义权限逻辑
     *
     * @param entityCode
     * @return
     */
    public String getReadRightFilter(int entityCode) {
        StringBuffer filter = new StringBuffer();
        try {
            Entity entity = pm.getMetadataManager().getEntity(entityCode);

            //内部实体不允许通用查询
            if (SystemEntities.isInternalEntity(entity.getName())) {
                return String.valueOf(false);
            }

            String mainField = "";
            //明细实体使用所属实体的权限
            if (entity.isDetailEntityFlag()) {
                mainField = entity.getMainDetailField().getName() + ".";
                entity = entity.getMainEntity();
            }
            EntityRecord entityQueryAuthority = customSystemService.queryUserEntityQueryAuthority(entity.getName(), callerContext.getCallerID());
            if (entityQueryAuthority!=null){
                //实体权限 sql拼接
                Integer scopeType = entityQueryAuthority.getFieldValue("scope_type");
                //权限字段
                String scopeColumn = entityQueryAuthority.getFieldValue("scope_column");
                Boolean isUnit=true;
                List<String> scopeColumns=new ArrayList<>();

                    // 处理多个权限字段的逻辑
                    scopeColumns= Optional.ofNullable(scopeColumn)
                            .map(s -> Arrays.stream(s.split(","))
                                    .map(String::trim)
                                    .filter(str -> !str.isEmpty())
                                    .collect(Collectors.toList()))
                            .orElse(Collections.emptyList());
                if (scopeType!=null && scopeType!=1 && scopeType!=2){
                    //判断当前字段引用的实体
                    for (String fieldName : scopeColumns){
                        Field field = entity.getField(fieldName);
                        Set<Entity> referTo = field.getReferTo();
                        if (!CollectionUtils.isEmpty(referTo)){
                            List<Entity> entities = new ArrayList<>(referTo);
                            String name = entities.get(0).getName();
                            if ("Unit".equals(name)){
                                isUnit=true;
                            }else if("Department".equals(name)){
                                isUnit=false;
                            }else {
                                throw new RuntimeException("权限实体错误");
                            }
                        }
                        break;
                    }
                }

                List<String> obtainAuthorityDataId;
// 构建SQL过滤条件
                if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ALL)) { // 全部
                    filter.append(true); // 直接返回true条件
                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.SELF)) { // 本人
                    buildOrConditions(filter, scopeColumns, mainField, "'" + callerContext.getCallerId() + "'", "=");
                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ORG)) { // 本单位
                    if (isUnit){
                        obtainAuthorityDataId= customSystemService.departmentsIsUnit(Arrays.asList(callerContext.getDepartmentId()));
                    }else{
                        obtainAuthorityDataId=Arrays.asList(callerContext.getDepartmentId());
                    }
                    if (!obtainAuthorityDataId.isEmpty()) {
                        buildOrConditions(filter, scopeColumns, mainField, "'" + obtainAuthorityDataId + "'", "=");
                    } else {
                        filter.append(false); // 无单位时返回false
                    }
                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ORG_AND_SUB)) { // 本单位及以下
                    obtainAuthorityDataId = departmentService.getChildrenDepartment(callerContext.getDepartmentId());
                    if (isUnit){
                         obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
                    }
                    if (!obtainAuthorityDataId.isEmpty()) {
                        buildInConditions(filter, scopeColumns, mainField, obtainAuthorityDataId);
                    } else {
                        filter.append(false);
                    }
                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ANCESTOR_ORG_AND_SELF)) { // 上级单位及以下
                    ID parentDepartmentId = userService.getParentDepartmentId(callerContext.getDepartmentID());
                    String parentId = parentDepartmentId == null ? callerContext.getDepartmentId() : parentDepartmentId.getId();
                    obtainAuthorityDataId = departmentService.getChildrenDepartment(parentId);
                    if (isUnit){
                        obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
                    }
                    if (!obtainAuthorityDataId.isEmpty()) {
                        buildInConditions(filter, scopeColumns, mainField, obtainAuthorityDataId);
                    } else {
                        filter.append(false);
                    }
                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.THE_MAIN_ENTITY_AND_BELOW)) { //主体单位及以下
                    //查询主体单位的关联部门
                    ID mainUnitDepartmentId=customSystemService.queryTheSubjectUnit(false,callerContext.getDepartmentID());
                    if (mainUnitDepartmentId==null)return filter.append(false).toString();
                    obtainAuthorityDataId = departmentService.getChildrenDepartment(mainUnitDepartmentId.getId());
                    if (isUnit){
                        obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
                    }
                    if (!obtainAuthorityDataId.isEmpty()) {
                        buildInConditions(filter, scopeColumns, mainField, obtainAuthorityDataId);
                    } else {
                        filter.append(false);
                    }

                } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.THE_MAIN_UNITS_AND_DEPARTMENTS)) { //主体单位及科室
                    obtainAuthorityDataId= customSystemService.queryTheMainUnitsAndDepartmentsByDepartment(isUnit,callerContext.getDepartmentID());
                    if (!obtainAuthorityDataId.isEmpty()) {
                        buildInConditions(filter, scopeColumns, mainField, obtainAuthorityDataId);
                    } else {
                        filter.append(false);
                    }

                } else {
                    filter.append(false);
                }
            }else{
                Integer entityRight = getEntityRight(EntityRightEnum.query.getCode(entity.getEntityCode()));

                entityRight = getEntityRight(entity,entityRight);

                if (entityRight == null || entityRight == 0) {//无权限
                    filter.append(false);
                } else if (entityRight == 10) {//本人
                    filter.append(mainField).append("ownerUser = '").append(callerContext.getCallerId()).append("'");
                } else if (entityRight == 20) {//本部门

                    filter.append(mainField).append(getDepartmentFieldName(entity)).append(" = '").append(callerContext.getDepartmentId()).append("'");
                } else if (entityRight == 30) {//部门及以下
                    List<String> childrenDepartment = departmentService.getChildrenDepartment(callerContext.getDepartmentId());
                    filter.append(mainField).append(getDepartmentFieldName(entity)).append(" in ('").append(String.join("','", childrenDepartment)).append("')");
                } else if (entityRight == 40) {//上级部门及以下
                    ID parentDepartmentId = userService.getParentDepartmentId(callerContext.getDepartmentID());
                    String parentId = parentDepartmentId == null ? callerContext.getDepartmentId() : parentDepartmentId.getId();
                    List<String> childrenDepartment = departmentService.getChildrenDepartment(parentId);
                    filter.append(mainField).append(getDepartmentFieldName(entity)).append(" in ('").append(String.join("','", childrenDepartment)).append("')");
                } else if (entityRight == 50) {//全部
                    filter.append(true);
                } else {
                    //未知的权限代码统一视为无权限
                    filter.append(false);
                }
            }

        } catch (Exception e) {
            filter.append(false);
            log.error("权限逻辑异常",e);
        }

        return filter.toString();
    }

    // 辅助方法：构建OR连接的等值条件
    private void buildOrConditions(StringBuffer filter, List<String> columns, String prefix, String value, String operator) {
        if (columns.isEmpty()) {
            filter.append("1=0");
            return;
        }
        filter.append("(");
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) filter.append(" OR ");
            filter.append(prefix).append(columns.get(i)).append(" ").append(operator).append(" ").append(value);
        }
        filter.append(")");
    }

    // 辅助方法：构建OR连接的IN条件
    private void buildInConditions(StringBuffer filter, List<String> columns, String prefix, List<String> values) {
        if (columns.isEmpty() || values.isEmpty()) {
            filter.append("1=0");
            return;
        }
        String inValues = "'" + String.join("','", values) + "'";
        filter.append("(");
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) filter.append(" OR ");
            filter.append(prefix).append(columns.get(i)).append(" IN (").append(inValues).append(")");
        }
        filter.append(")");
    }


    private String getDepartmentFieldName(Entity entity){
        if(entity.getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE){
            return entity.getIdField().getName();
        }
        return CommonFields.ownerDepartment;
    }

    /**
     * 合法权限编码集合
     */
    private final List<Integer> ENTITY_RIGHT_ARRAY = Arrays.asList(0,10,20,30,40,50);


    /**
     * 获取合法权限编码
     * 根据实体属性会对权限编码做清洗处理
     * @param entity 相关实体
     * @param entityRight 权限编码
     * @return 合法权限编码
     */
    private Integer getEntityRight(Entity entity,Integer entityRight){
        //非法权限编码视为无权限
        if(entityRight == null || !ENTITY_RIGHT_ARRAY.contains(entityRight)){
            return 0;
        }
        if(entity.getEntityCode() == SystemEntityCodes.DEPARTMENT_CODE){
            //部门实体 不存在本人权限
            if(entityRight == 10){
                return 0;
            }
        }else if (!entity.isAuthorizable() && entityRight != 50) {
            //非记录级权限实体只存在 有权限和无权限
            entityRight = 0;
        }
        return entityRight;
    }


}
