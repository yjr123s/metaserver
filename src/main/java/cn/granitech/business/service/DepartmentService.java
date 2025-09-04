package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.FilterHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.pojo.FormQueryResult;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2021/3/2 17:47
 * @Version: 1.0
 */

@Service
public class DepartmentService {

    private static final String ID_STR = "id";
    private static final String CHILDREN_STR = "children";

    @Autowired
    CrudService crudService;

    @Autowired
    UserService userService;

    @Autowired
    PersistenceManager pm;

    @Transactional
    public List<Map<String, Object>> getDepartmentTree() {
        return userService.buildDepartmentTree();
    }

    @Transactional
    public List<Map<String, Object>> getTreeDataByParent(String parentId) {
        String filter="";
        if(ObjectUtil.isNotEmpty(parentId)){
            ID DptId = StringUtils.isBlank(parentId) ? null : ID.valueOf(parentId);
            filter = String.format(" parentdepartmentid = '%s' ", DptId.getId());
        }else{
            filter = " parentdepartmentid is null ";
        }
        //通过批次查指标，和info中数据
        String filterSQL = "select departmentid as departmentId,parentdepartmentid as parentDepartmentId,departmentname as departmentName,description from t_department where isdeleted=0 "+FilterHelper.AND+filter+";";
        List<Map<String, Object>> entityRecords = crudService.queryListBySql(filterSQL);
        List<Map<String, Object>> entityRecords1=new ArrayList<>();
        for(Map<String, Object> entityRecord: entityRecords){
            String filter1 = String.format(" parentDepartmentId = '%s' ", ID.valueOf(entityRecord.get("departmentId")).getId());
             List<EntityRecord> re=crudService.queryListRecord(SystemEntities.Department, filter1, null, null, null);
             if(ObjectUtil.isNotEmpty(re)&&re.size()>0){
                 entityRecord.put("leaf",false);
             }else{
                 entityRecord.put("leaf",true);
             }
             entityRecords1.add(entityRecord);
        }
        return entityRecords1;
    }

    /**
     * 获取指定部门的所有子部门
     * （包括本身）
     *
     * @return
     */
    @Transactional
    public List<String> getChildrenDepartment(String departmentId) {
        List<String> subDepartmentIdList = new ArrayList<>();
        List<Map<String, Object>> departmentTree = getDepartmentTree();

        Map<String, Object> department = findDepartment(departmentTree, departmentId);
        if (department == null || department.isEmpty()) {
            subDepartmentIdList.add(departmentId);
            return subDepartmentIdList;
        }

        putChildrenDepartmentId(subDepartmentIdList, department);

        return subDepartmentIdList;
    }


    /**
     * 递归获取部门及其子部门Id
     *
     * @param departmentIdList
     * @param department
     */
    public static void putChildrenDepartmentId(List<String> departmentIdList, Map<String, Object> department) {
        departmentIdList.add((String) department.get(ID_STR));
        List<Map<String, Object>> children = (List<Map<String, Object>>) department.get(CHILDREN_STR);
        if (children != null) {
            for (Map<String, Object> child : children) {
                putChildrenDepartmentId(departmentIdList, child);
            }
        }
    }

    /**
     * 递归找对应的部门节点
     *
     * @return
     */
    private Map<String, Object> findDepartment(List<Map<String, Object>> departmentTree, String departmentId) {
        for (Map<String, Object> map : departmentTree) {
            String id = (String) map.get(ID_STR);
            if (id.equals(departmentId)) {
                return map;
            } else {
                Map<String, Object> result = findDepartment((List<Map<String, Object>>) map.get(CHILDREN_STR), departmentId);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }


    /**
     * 获取指定部门
     *
     * @return
     */
    @Transactional
    public Map<String, Object> getDepartmentById(String departmentId) {
        Map<String, Object> department = findDepartment(getDepartmentTree(), departmentId);
        return department;
    }


    @Transactional
    public FormQueryResult saveDepartment(String entityName, String recordId, Map<String, Object> dataMap) {
        if (SystemEntityCodes.ROOT_DEPARTMENT_ID.equals(recordId)) {
            throw new IllegalArgumentException("根部门节点禁止编辑！");
        }

        ID newDptId = StringUtils.isBlank(recordId) ? null : ID.valueOf(recordId);
        String newDptName = (String) dataMap.get("departmentName");
        if (userService.checkSameDepartmentName(newDptName, newDptId)) {  // 部门名称禁止重复！！
            throw new IllegalArgumentException("存在多个相同的部门名称，请删除重复部门！");
        }

        if(StrUtil.isNotBlank(recordId) && dataMap.containsKey("parentDepartmentId")){
            List<String> childrenDepartment = getChildrenDepartment(recordId);
            if(childrenDepartment.contains(((Map<String, String>) dataMap.get("parentDepartmentId")).get("id"))){
                throw new IllegalArgumentException("上级部门不可设置为自己的子部门！");
            }
        }

        FormQueryResult formQueryResult = crudService.saveRecord(entityName, recordId, dataMap);
        userService.loadDepartmentCache();
        return formQueryResult;
}

    @Transactional
    public Boolean deleteDepartment(ID departmentId) {
        // 检查如果有子部门禁止删除
        Set<ID> childrenIdSet = userService.getChildrenDepartmentIdList(departmentId);
        if (childrenIdSet.size() > 1) {
            throw new IllegalStateException("当前部门存在子部门，不可删除！");
        }

        Set<ID> userListById = userService.getUserListById(departmentId);
        if(!userListById.isEmpty()){
            throw new ServiceException("当前部门下存在用户，不可删除！");
        }

        if (SystemEntityCodes.ROOT_DEPARTMENT_ID.equals(departmentId.toString())) {
            throw new IllegalArgumentException("根部门节点禁止删除！");
        }

        Boolean result = crudService.delete(departmentId);
        if (result) {
            // 重新加载部门缓存
            userService.loadDepartmentCache();
        }

        return result;
    }


    @Transactional
    public List<EntityRecord> listDepartment(String search,String filterSql) {
        String filter = String.format("[departmentName] like '%%%s%%' ", StringUtils.isNotBlank(search) ? search : "");
        filter = FilterHelper.joinFilters(FilterHelper.AND,filter,filterSql);
        return crudService.queryListRecord(SystemEntities.Department, filter, null, null, null,
                UserService.DEPARTMENT_ID, UserService.DEPARTMENT_NAME, UserService.PARENT_DEPARTMENT_ID, UserService.DPT_OWNER_USER);
    }

}
