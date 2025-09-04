package cn.granitech.business.service;

import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.JsonHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.constant.EntityQueryAuthorityConstant;
import cn.granitech.web.enumration.EntityRightEnum;
import cn.granitech.web.enumration.SystemConstantEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.KeyValueEntry;
import cn.granitech.web.pojo.RoleDTO;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 自定义系统功能
 */
@Service
public class CustomSystemService extends BaseService{
    @Autowired
    private CrudService crudService;
    @Resource
    private PersistenceManager pm;
    @Autowired
    private OptionManagerService optionManagerService;
    @Autowired
    private SystemConstantService systemConstantService;
    @Autowired
    private EntityManagerService entityManagerService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    //系统项缓存
    private final Map<String, Object> _systemConstantCache = new LinkedHashMap<>();
    private static final String systemName="customRight";
    /**
     * 查询权限常量
     * @param pageNo
     * @param pageSize
     *  @param systemConstantId
     * @param tag 标签
     * @param permissionName 权限名称
     * @return
     */
    public Map<String,Object> queryPermissionConstant(Integer pageNo,Integer pageSize,String systemConstantId,Integer tag,String permissionName){
        Pagination pagination=null;
        StringBuilder filter=new StringBuilder();
        if (StringUtils.isBlank(systemConstantId)){
            filter.append("( superior is null or superior='' )");
            pagination=new Pagination();
            pagination.setPageNo(pageNo);
            pagination.setPageSize(pageSize);
        }else{
            filter.append(String.format(" superior = '%s'", systemConstantId ));
        }
        if (tag!=null && tag!=0){
            filter.append(" and tag = "+tag+" ");
        }
        if (StringUtils.isNotBlank(permissionName)){
            filter.append(" and label like '%"+permissionName+"%'");
        }
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter.toString(), null, "displayOrder desc", pagination, null);
        entityRecords.stream().forEach(entityRecord->{
            Map<String, String> labelsMap = entityRecord.getLabelsMap();
            Map<String, Object> valuesMap = entityRecord.getValuesMap();
            if (!CollectionUtils.isEmpty(labelsMap)){
                Map<String, String> newMap = labelsMap.entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> "label" + entry.getKey(),
                                entry -> entry.getValue() == null ? "" : entry.getValue()
                        ));
                valuesMap.putAll(newMap);
                Object permissionType = valuesMap.get("permission_type");
                if (permissionType!=null && ((Integer)permissionType)==1){
                    valuesMap.put("hasChildren", true);
                }else{
                    valuesMap.put("hasChildren", false);
                }
            }
        });
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("entityRecords",entityRecords);
        resultMap.put("total", pagination==null?0:pagination.getTotal());
        return resultMap;

    }

    /**
     * 查询自定义权限新增编辑选项值
     * @return
     */
    public Map<String,Object> querySystemConstantOptionValue(){
        List<OptionModel> tagOption = optionManagerService.getOptionList(SystemEntities.SystemConstant, "tag");
        List<OptionModel> permissionTypeOption  = optionManagerService.getOptionList(SystemEntities.SystemConstant, "permission_type");
        //查询所有菜单权限
        String filter="permission_type = 1";
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, "displayOrder", null, "systemConstantId", "label");
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("entityRecords",entityRecords);
        resultMap.put("tagOption",tagOption);
        resultMap.put("permissionTypeOption",permissionTypeOption);
        return resultMap;
    }

    /**
     * 判断常量值是否重复
     * @param systemConstant
     * @return
     */
    private Map<String,Object> whetherToRepeat(Map<String,Object> systemConstant){
        Map<String,Object> resultMap=new HashMap<>();
        Object value = systemConstant.get("value");
        String filter=String.format("value = '%s'", value);
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, null, null, "systemConstantId");
        if (!CollectionUtils.isEmpty(entityRecords)){
            //值有存在 不能重复
            resultMap.put("message","已存在常量值【"+value+"】选项");
            resultMap.put("code",500);
            return resultMap;
        }
        return null;
    }
    /**
     * 新增系统权限常量
     * @param systemConstant
     * @return
     */
    public Map<String,Object> saveSystemConstant(Map<String,Object> systemConstant){
        Map<String, Object> whetherToRepeat = whetherToRepeat(systemConstant);
        if (whetherToRepeat!=null){
            return whetherToRepeat;
        }
        //查询排序值
        Map<String, Object> map = crudService.queryMapBySql("SELECT max(displayorder) as max_displayorder FROM t_system_constant");
        Integer maxDisplayorder = DataProcessingUtil.parseInteger(map.get("max_displayorder"));
        systemConstant.put("systemName", systemName);
        systemConstant.put("displayOrder", maxDisplayorder+=1);
        super.saveOrUpdateRecord(SystemEntities.SystemConstant, null, systemConstant);
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("code",200);
        resultMap.put("message","新增成功!");
        updateSystemConstantRedis();
        return resultMap;
    }

    /**
     * 修改系统权限常量
     * @param systemConstant
     * @return
     */
    public Map<String,Object> updateSystemConstant(Map<String,Object> systemConstant){
        ID id = ID.valueOf(systemConstant.get("systemConstantId"));
        EntityRecord entityRecord = super.queryRecordById(id, "value");
        String value = String.valueOf(systemConstant.get("value"));
        //判断常量值是否修改了
        if (!value.equals(entityRecord.getFieldValue("value"))){
            Map<String, Object> whetherToRepeat = whetherToRepeat(systemConstant);
            if (whetherToRepeat!=null){
                return whetherToRepeat;
            }
        }
        super.saveOrUpdateRecord(SystemEntities.SystemConstant,id,systemConstant);
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("code",200);
        resultMap.put("message","修改成功!");
        updateSystemConstantRedis();
        return resultMap;
    }

    /**
     * 删除系统常量
     * @param conditions
     * @return
     */
    @Transactional
    public Boolean removeSystemConstant(Map<String,Object> conditions){
        String systemConstantId = String.valueOf(conditions.get("systemConstantId"));
        Object permissionTypeObj = conditions.get("permission_type");
        super.deleteRecord(ID.valueOf(systemConstantId));//删除自己
        if (permissionTypeObj!=null && DataProcessingUtil.parseInteger(permissionTypeObj)==1){
            String filter = String.format(" superior = '%s'", systemConstantId);
            List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, null, null, "systemConstantId");
            if (!CollectionUtils.isEmpty(entityRecords)){
                for (EntityRecord entityRecord : entityRecords){
                    Object systemConstantId1 = entityRecord.getFieldValue("systemConstantId");
                    super.deleteRecord(ID.valueOf(systemConstantId1));//删除下级
                }
            }
        }
        updateSystemConstantRedis();
        return true;
    }

    /**
     * 查询所有标签
     * @return
     */
    private List<Map<String,Object>> queryAllTags(){
        List<OptionModel> tagOption = optionManagerService.getOptionList(SystemEntities.SystemConstant, "tag");
        return tagOption.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", String.valueOf(item.getValue()));
            map.put("label", item.getLabel());
            map.put("children", new ArrayList<>());
            map.put("leaf", false);
            map.put("type", "tag");
            return map;
        }).collect(Collectors.toList());
    }
    /**
     * 角色设置自定义权限树形结构返回
     * @param type
     * @param queryValue
     * @return
     */
    public List<Map<String,Object>> querySystemConstantTree(String type, Object queryValue){
        if (StringUtils.isBlank(type) && Objects.isNull(queryValue)){
            return queryAllTags();
        }



        if ("tag".equals(type)){
            //通过标签查询它下面所有菜单
            Integer tagValue = DataProcessingUtil.parseInteger(queryValue);
            String filter=String.format("tag = %d and permission_type = %d",tagValue,1);
            List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, "displayOrder desc", null, "label", "value", "systemConstantId");
            return entityRecords.stream().map(map -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", map.getFieldValue("systemConstantId"));
                node.put("label", map.getFieldValue("label"));
                node.put("value", map.getFieldValue("value"));
                node.put("partnerId", tagValue);
                node.put("children", new ArrayList<>());
                node.put("leaf", false);
                node.put("type", "superior");
                return node;
            }).collect(Collectors.toList());
        }else if("superior".equals(type)){
            String filter = String.format("superior = '%s'", queryValue);
            List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, "displayOrder desc", null, "label", "value", "systemConstantId");
            return entityRecords.stream().map(map -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", map.getFieldValue("systemConstantId"));
                node.put("label", map.getFieldValue("label"));
                node.put("partnerId",queryValue );
                node.put("value", map.getFieldValue("value"));
                node.put("leaf", true);
                return node;
            }).collect(Collectors.toList());
        }
        return null;
    }
    /**
     * 查询级联查询菜单控制权限
     */
    public List<Map<String, Object>> queryCascadingMenuPermissions() {
        String filter = "permission_type = 1";
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, filter, null, null, null, "tag", "value", "label");
        List<OptionModel> tagOptions = optionManagerService.getOptionList(SystemEntities.SystemConstant, "tag");

        // 首先根据 tag 对 entityRecords 进行分组
        Map<String, List<EntityRecord>> groupedByTag = entityRecords.stream()
                .collect(Collectors.groupingBy(item -> item.getFieldValue("tag").toString()));

        // 然后将分组结果转换为适合级联选择器的格式，并使用 OptionModel 作为一级选项
        List<Map<String, Object>> cascaderOptions = tagOptions.stream()
                .map(option -> {
                    Map<String, Object> parent = new HashMap<>();
                    String tag = option.getValue().toString(); // 假设 OptionModel 的 value 字段与 entityRecords 中的 tag 字段对应

                    // 获取该 tag 下的所有子项
                    List<EntityRecord> childrenEntityRecords = groupedByTag.getOrDefault(tag, Collections.emptyList());

                    // 将子项 EntityRecord 转换为 Map 形式
                    List<Map<String, Object>> children = childrenEntityRecords.stream()
                            .map(child -> {
                                Map<String, Object> childMap = new HashMap<>();
                                childMap.put("value", child.getFieldValue("value"));
                                childMap.put("label", child.getFieldValue("label"));
                                return childMap;
                            })
                            .collect(Collectors.toList());

                    // 使用 OptionModel 的字段填充父级选项
                    parent.put("value", option.getValue());
                    parent.put("label", option.getLabel()); // 使用 OptionModel 中更友好的标签名
                    parent.put("children", children);

                    return parent;
                })
                .collect(Collectors.toList());

        return cascaderOptions;
    }

    //更新权限常量缓存
    private void updateSystemConstantRedis(){
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.SystemConstant, null, null, null, null, "value", "label");
        List<KeyValueEntry<String, String>> systemConstantList = new ArrayList<>();
        entityRecords.stream().forEach(item -> {

            KeyValueEntry<String, String> stringStringKeyValueEntry = new KeyValueEntry<>(item.getFieldValue("label"),
                    item.getFieldValue("value"));
            systemConstantList.add(stringStringKeyValueEntry);

        });
        reloadSystemConstant(systemName, systemConstantList);
    }
    /**
     * 加载系统项缓存
     */
    private void reloadSystemConstant(String systemName,List<KeyValueEntry<String, String>> keyValueEntrieList) {
        _systemConstantCache.put(systemName,keyValueEntrieList);
        if(systemName.equals(SystemConstantEnum.CUSTOM_RIGHT.getSystemName())){
            roleService.loadRoleCache(ID.valueOf(SystemEntityCodes.ADMIN_ROLE_ID));
        }
    }
    /*-------------------------------------------------------角色自定义查看数据权限功能---------------------------------------------------------*/

    /**
     * 查询实体定义权限
     * @param entityName
     * @param scopeName
     */
    public List<Map<String, Object>> queryEntityCustomPermissions(String entityName,String scopeName){
        StringBuilder filter=new StringBuilder();
        filter.append(String.format(" entity_english_name = '%s' ", entityName));
        if (StringUtils.isNotBlank(scopeName)){
            filter.append(String.format(" and scope_name like '%%%s%%' ", scopeName));
        }
        QuerySchema querySchema=new QuerySchema();
        querySchema.setSelectFields("scope_type,scope_value,scope_code,entity_id,role_PermissionsId,scope_name,scope_class,remark,scope_status,scope_column,entity_name,entity_english_name");
        querySchema.setFilter(filter.toString());
        querySchema.setSort("modifiedOn desc");
        querySchema.setMainEntity("Role_Permissions");
        List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, null);
        return resultList;
    }

    /**
     * 新增或修改实体定义权限
     * @param data
     * @return
     */
    public Boolean saveOrUpdateEntityCustomPermissions(Map<String,Object> data){
        Object recordId = data.get("role_PermissionsId");
        crudService.saveOrUpdateRecord("Role_Permissions", recordId==null?null:ID.valueOf(recordId), data);
        return true;
    }

    /**
     * 查询新增或修改实体定义权限表单选项值
     * @return
     */
    public Map<String,Object> queryPermissionsOptions(){
        List<OptionModel> scopeTypeOptionList = optionManagerService.getOptionList("Role_Permissions", "scope_type");
        List<OptionModel> scopeStatusOptionList = optionManagerService.getOptionList("Role_Permissions", "scope_status");
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("scopeTypeOptionList",scopeTypeOptionList);
        resultMap.put("scopeStatusOptionList",scopeStatusOptionList);
        return resultMap;
    }

    /**
     * 删除实体定义权限
     * @param rolePermissionsId
     * @return
     */
    public Boolean removeEntityCustomPermissions(Map<String,Object> rolePermissionsId){
        super.deleteRecord(ID.valueOf(rolePermissionsId.get("rolePermissionsId")));
        return true;
    }

    /**
     * 查询 实体查询权限
     * @param type
     * @param queryValue
     * @return
     */
    public List<Map<String,Object>> queryEntityQueryAuthority(String roleId,String type, Object queryValue){
        //查询所有标签
        if (StringUtils.isBlank(type) && Objects.isNull(queryValue)){
            List<String> tagsList = entityManagerService.getAllTagsOfEntity(null);
            return tagsList.stream().map(tag -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", tag);
                map.put("label", tag);
                map.put("value", tag);
                map.put("children", new ArrayList<>());
                map.put("leaf", false);
                map.put("type", "tag");
                return map;
            }).collect(Collectors.toList());
        }else  if ("tag".equals(type)){
            String sql=String.format("SELECT label,name FROM t_meta_entity where tags='%s'", queryValue);
            List<Map<String, Object>> entityList = crudService.queryListBySql(sql);
            return entityList.stream().map(map -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", map.get("name"));
                node.put("label", map.get("label"));
                node.put("value", map.get("name"));
                node.put("parentId", queryValue);
                node.put("children", new ArrayList<>());
                node.put("leaf", false);
                node.put("type", "entity");
                return node;
            }).collect(Collectors.toList());
        }else if ("entity".equals(type)){
            //查询当前角色已经选择的实体查看权限
            EntityRecord entityRecord = crudService.queryById(ID.valueOf(roleId),"entity_query_authority");
            String entityQueryAuthority = entityRecord.getFieldValue("entity_query_authority");
            Collection<String> values=new ArrayList<>();
            if (StringUtils.isNotBlank(entityQueryAuthority)){
                try {
                    ObjectMapper objectMapper=new ObjectMapper();
                    //转成对象
                    Map<String, String> authorityMap = objectMapper.readValue(
                            entityQueryAuthority,
                            new TypeReference<Map<String, String>>() {}
                    );
                    values = authorityMap.values();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            String filter=String.format("entity_english_name = '%s'", queryValue);
            QuerySchema querySchema=new QuerySchema();
            querySchema.setSelectFields("scope_type,scope_value,scope_code,entity_id,role_PermissionsId,scope_name,scope_class,remark,scope_status,scope_column,entity_name,entity_english_name");
            querySchema.setFilter(filter);
            querySchema.setSort("modifiedOn desc");
            querySchema.setMainEntity("Role_Permissions");
            List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, null);
            Collection<String> finalValues = values;
            return resultList.stream().map(map -> {
                Map<String, Object> node = new HashMap<>();
                Object rolePermissionsId = map.get("role_PermissionsId");
                node.put("id",rolePermissionsId);
                node.put("label", map.get("scope_name"));
                node.put("value",rolePermissionsId);
                node.put("scope_type", map.get("scope_type"));
                node.put("parentId", queryValue);
                node.put("children", new ArrayList<>());
                node.put("leaf", true);
                node.put("type", "authority");
                if (finalValues.contains(rolePermissionsId)){
                    node.put("checked",true);
                }
                return node;
            }).collect(Collectors.toList());


        }


        return  null;
    }

    /**
     * 保存 实体查询权限
     * @param entityQueryAuthorityData
     * @return
     */
    public Boolean saveEntityQueryAuthority(Map<String, Object> entityQueryAuthorityData) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();

        // 获取角色实体
        EntityRecord entityRecord = crudService.queryById(ID.valueOf(entityQueryAuthorityData.get("roleId")));

        String entityQueryAuthority = entityRecord.getFieldValue("entity_query_authority");

        Map<String, String> entityQueryAuthorityMap = new HashMap<>();

        if (StringUtils.isNotBlank(entityQueryAuthority)) {
            entityQueryAuthorityMap = objectMapper.readValue(
                    entityQueryAuthority,
                    new TypeReference<Map<String, String>>() {}
            );
        }

        // 获取 authorityMap 并转换结构
        Map<String, String> authorityHashMap = new HashMap<>();
        Object authorityMap1 = entityQueryAuthorityData.get("authorityMap");
        if (!ObjectUtils.isEmpty(authorityMap1)) {
            if (authorityMap1 instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, String> tempMap = (Map<String, String>) authorityMap1;
                authorityHashMap = tempMap;
            }
        }

        entityQueryAuthorityMap.putAll(authorityHashMap);

        // 更新记录
        entityRecord.setFieldValue("entity_query_authority", JSONObject.toJSONString(entityQueryAuthorityMap));
        super.saveOrUpdateRecord(entityRecord.getFieldValue("roleId"), entityRecord);

        return true;
    }
    //查询当前用户所有角色下的实体查看权限 注：多个角色相同实体权限只取权限最大的
    public EntityRecord queryUserEntityQueryAuthority(String entityName, ID userId) {
        List<ID> roleList = userService.getRoleIDListOfUser(userId);
        if (roleList.isEmpty()) return null;

        String roleToString = roleList.stream()
                .map(role -> "'" + role.getId() + "'")
                .collect(Collectors.joining(","));

        String roleFilter = String.format("roleId in (%s)", roleToString);
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.Role, roleFilter, null, null, null, "entity_query_authority");

        List<String> rolePermissionsList = new ArrayList<>();
        ObjectMapper objectMapper=new ObjectMapper();
        for (EntityRecord entityRecord : entityRecords) {
            String entityQueryAuthority = entityRecord.getFieldValue("entity_query_authority");
            if (StringUtils.isNotBlank(entityQueryAuthority) && entityQueryAuthority.contains(entityName)) {
                try {
                    Map<String, String> authorityMap = objectMapper.readValue(
                            entityQueryAuthority,
                            new TypeReference<Map<String, String>>() {}
                    );
                    String authorityId = authorityMap.get(entityName);
                    if (StringUtils.isNotBlank(authorityId)) {
                        rolePermissionsList.add(authorityId);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        if (rolePermissionsList.isEmpty()) return null;

        String rolePermissionsIds = rolePermissionsList.stream()
                .map(item -> "'" + item + "'")
                .collect(Collectors.joining(","));

        String rolePermissionsFilter = String.format("role_PermissionsId in (%s)", rolePermissionsIds);

        List<EntityRecord> rolePermissionsRecords = crudService.queryListRecord("Role_Permissions", rolePermissionsFilter, null, null, null);

        Optional<EntityRecord> maxAuthorityRecordOpt = getMaxAuthority(rolePermissionsRecords);

        return maxAuthorityRecordOpt.orElse(null);
    }

    private Optional<EntityRecord> getMaxAuthority(List<EntityRecord> rolePermissionsRecords) {
        return rolePermissionsRecords.stream()
                .min(Comparator.comparingInt(record -> {
                    Integer scopeType = record.getFieldValue("scope_type");
                    return EntityQueryAuthorityConstant.PRIORITY.getOrDefault(scopeType, Integer.MAX_VALUE);
                }));
    }

    //查询当前部门关联的单位
    public  List<String> departmentsIsUnit(List<String> departments){
        String departmentsStr = departments.stream().map(item -> "'" + item + "'").collect(Collectors.joining(","));
        String filter=String.format("dept_id in (%s)",departmentsStr);
        List<EntityRecord> entityRecord = crudService.queryListRecord("Unit", filter, null, null, null,"unitId");
        List<String> unitIds = entityRecord.stream().map(item -> ((ID)item.getFieldValue("unitId")).getId()).collect(Collectors.toList());
        return unitIds;
    }

    /**
     * 查询对应的主体单位部门id
     * @param id
     * @return
     */
    public ID queryTheSubjectUnit(Boolean isParentId,ID id) {
        String deptId = id.getId();
        String filter;
        if (isParentId){
            filter = String.format("unitId = '%s'", deptId);
        }else{
            filter = String.format("dept_id = '%s'", deptId);
        }
        // 查询当前单位信息
        EntityRecord entityRecord = crudService.queryOneRecord(
                "Unit", filter, null, null,
                "dept_id", "parent_id", "is_main_unit"
        );
        if (entityRecord == null) {
            return null;
        }
        Boolean isMain = entityRecord.getFieldValue("is_main_unit");
        if (isMain != null && isMain) {
            // 当前单位是主体单位，返回
            return  entityRecord.getFieldValue("dept_id");
        }
        // 当前不是主体单位，获取上级单位ID
        ID parentId =  entityRecord.getFieldValue("parent_id");
        if (parentId == null || parentId.getId() == null) {
            // 没有上级单位了，也没找到主体单位
            return null;
        }
        // 递归查找上级单位
        return queryTheSubjectUnit(true,parentId);
    }

    /**
     * 通过部门Id查询主体单位及科室
     * @param department
     * @return
     */
    public List<String> queryTheMainUnitsAndDepartmentsByDepartment(Boolean isUnit,ID department){
        List<Map<String, Object>> unitIds = crudService.queryListBySql(queryTheMainUnitsAndDepartmentsSql(department.getId()));
        String opt;
        if (isUnit){
            opt="unitid";
        }else{
            opt="c_dept_id";
        }
        return unitIds.stream().map(item ->String.valueOf(item.get(opt))).collect(Collectors.toList());
    }

    /**
     * 查询指定单位下所有单位
     * @param unitId
     * @return
     */
    public List<String> getChildrenUnit(String unitId){
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(getChildrenUnitSql(unitId));
        return resultListMap.stream().map(item->(String)item.get("unitid")).collect(Collectors.toList());
    }


    private String getChildrenUnitSql(String unitId){
        return String.format("WITH RECURSIVE unit_hierarchy AS (\n" +
                "    SELECT \n" +
                "        unitid,\n" +
                "        c_parent_id\n" +
                "    FROM \n" +
                "        t_unit\n" +
                "    WHERE \n" +
                "        unitid = '%s'\n" +
                "        AND isdeleted = 0\n" +
                "\n" +
                "    UNION ALL\n" +
                "\n" +
                "    -- 递归查询子级单位\n" +
                "    SELECT \n" +
                "        u.unitid,\n" +
                "        u.c_parent_id\n" +
                "    FROM \n" +
                "        t_unit u\n" +
                "    INNER JOIN \n" +
                "        unit_hierarchy h \n" +
                "        ON u.c_parent_id = h.unitid  \n" +
                "    WHERE \n" +
                "        u.isdeleted = 0\n" +
                ")\n" +
                "SELECT unitid FROM unit_hierarchy",unitId);
    }

    /**
     * 通过部门Id查询主体单位及科室 所有单位Id
     * @param deptId
     * @return
     */
    private String queryTheMainUnitsAndDepartmentsSql(String deptId){
        return String.format("select c_dept_id,unitid from t_unit where c_related_entity_units =(\n" +
                "\tselect c_related_entity_units from t_unit where c_dept_id ='%s' and isdeleted=0\n" +
                ") and isdeleted=0", deptId);
    }

    /**
     * 通过单位id查询它下面的单位负责人的用户id
     * @param unitId
     * @return
     */
    public List<String> queryPersonInChargeOfTheUnit(ID unitId){
        if (unitId==null) return new ArrayList<>();
        List<Map<String, Object>> mapList = crudService.queryListBySql(queryPersonInChargeOfTheUnitSql(unitId.getId()));
        return mapList.stream().map(item -> String.valueOf(item.get("c_user_id")))
                .collect(Collectors.toList());
    }
    /**
     * 通过单位id查询它下面的单位负责人的用户id sql
     * @param unitId
     * @return
     */
    private String queryPersonInChargeOfTheUnitSql(String unitId){
        return String.format("select details.c_user_id from t_user_details as details\n" +
                "inner join t_unit as unit\n" +
                "on details.c_unit_id=unit.unitid\n" +
                "and  unit.isdeleted=0 and unit.unitid='%s'\n" +
                "inner join t_reference_list_map  as list\n" +
                "on entityname='User' and fieldname='roles' and toid='0000023-32ca3eb0e02543ae90319b158b34fab2' and details.c_user_id=objectid\n" +
                "where details.isdeleted=0", unitId);
    }


}
