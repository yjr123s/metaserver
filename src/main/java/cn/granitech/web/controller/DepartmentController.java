package cn.granitech.web.controller;

import cn.granitech.business.query.SqlInjectionHelper;
import cn.granitech.business.service.DepartmentService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/11/11 17:15
 * @Version: 1.0
 */

@RestController
@RequestMapping("/department")
public class DepartmentController extends CrudController {

    @Autowired
    DepartmentService departmentService;

    @RequestMapping("/treeData")
    public ResponseBean<List<Map<String, Object>>> getDepartmentTree() {
        List<Map<String, Object>> resultList = departmentService.getDepartmentTree();
        return new ResponseBean<>(200, null, "success", resultList);
    }
    @RequestMapping("/getTreeDataByParent")
    public ResponseBean<List<Map<String, Object>>> getTreeDataByParent(@RequestParam(value = "parentId",required = false) String parentId) {
        List<Map<String, Object>> resultList = departmentService.getTreeDataByParent(parentId);
        return new ResponseBean<>(200, null, "success", resultList);
    }

    @RequestMapping(value= "/saveDepartment", method = RequestMethod.POST)
    public ResponseBean<FormQueryResult> saveDepartment(@RequestParam("entity") String entityName,
                                                        @RequestParam(value = "id",required = false) String recordId,
                                                        @RequestBody Map<String, Object> dataMap) {
        FormQueryResult formQueryResult = departmentService.saveDepartment(entityName, recordId, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    @RequestMapping(value= "/deleteDepartment", method = RequestMethod.POST)
    public ResponseBean<Boolean> deleteDepartment(@RequestParam String departmentId) {
        Boolean result = departmentService.deleteDepartment(ID.valueOf(departmentId) );
        return ResponseHelper.ok(result, "success");
    }


    @RequestMapping("/listDepartment")
    public ResponseBean<List<Map<String, Object>>> listDepartment(@RequestParam(required = false) String search,@RequestBody(required = false) ListQueryRequestBody requestBody) {
        //检查查询文本是否可能含有sql注入问题
        SqlInjectionHelper.checkSearchTextHasSqlInjection(search);

        List<Map<String, Object>> resultList = new ArrayList<>();
        //借用ListQueryRequestBody获取参数，只是用ListQueryRequestBody中筛选相关部分
        String filterSql = null;
        if(requestBody != null){
            requestBody.setMainEntity(SystemEntities.Department);
            filterSql = requestBody.querySchema().getFilter();
        }
        List<EntityRecord> departmentList = departmentService.listDepartment(search,filterSql);
        for (EntityRecord departmentRecord : departmentList) {
            Map<String, Object> departmentMap = new HashMap<>();
            departmentMap.put(UserService.DEPARTMENT_ID, departmentRecord.getFieldValue(UserService.DEPARTMENT_ID).toString());
            departmentMap.put(UserService.DEPARTMENT_NAME, departmentRecord.getFieldValue(UserService.DEPARTMENT_NAME));
            departmentMap.put(UserService.PARENT_DEPARTMENT_ID, departmentRecord.getFieldValue(UserService.PARENT_DEPARTMENT_ID));
            ID dptOwnerUser = departmentRecord.getFieldValue(UserService.DPT_OWNER_USER);
            departmentMap.put(UserService.DPT_OWNER_USER, dptOwnerUser == null ? null : crudService.getIDName(dptOwnerUser.getId()));
            resultList.add(departmentMap);
        }
        return ResponseHelper.ok(resultList);
    }


}
