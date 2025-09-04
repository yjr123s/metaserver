package cn.granitech.web.controller;

import cn.granitech.business.service.CustomSystemService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.RoleDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 自定义系统功能
 */
@RestController
@RequestMapping("/custom/sys")
public class CustomSystemController {
    @Autowired
    private CustomSystemService customSystemService;

    @Autowired
    private UserService userService;

    /**
     *查询权限常量
     * @param pageNo
     * @param pageSize
     * @param systemConstantId
     * @param tag 标签
     * @param permissionName 权限名称
     * @return
     */
    @GetMapping("/queryPermissionConstant")
    public ResponseBean<?> queryPermissionConstant( @RequestParam(name="pageNo",defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name="pageSize",defaultValue = "10") Integer pageSize,
                                                    @RequestParam(name="systemConstantId",required = false)String systemConstantId,
                                                    @RequestParam(name="tag",required = false) Integer tag,
                                                    @RequestParam(name="permissionName",required = false) String permissionName) {
        return ResponseHelper.ok(customSystemService.queryPermissionConstant(pageNo,pageSize,systemConstantId,tag,permissionName));
    }
    /**
     * 查询自定义权限新增编辑选项值
     * @return
     */
    @GetMapping("/querySystemConstantOptionValue")
    public ResponseBean<?> querySystemConstantOptionValue(){
        return ResponseHelper.ok(customSystemService.querySystemConstantOptionValue());
    }
    /**
     * 新增系统权限常量
     * @return
     */
    @PostMapping("/saveSystemConstant")
    public ResponseBean<?> saveSystemConstant(@RequestBody Map<String,Object> systemConstant){
        return ResponseHelper.ok(customSystemService.saveSystemConstant(systemConstant));
    }
    /**
     * 修改系统权限常量
     * @return
     */
    @PostMapping("/updateSystemConstant")
    public ResponseBean<?> updateSystemConstant(@RequestBody Map<String,Object> systemConstant){
        return ResponseHelper.ok(customSystemService.updateSystemConstant(systemConstant));
    }
    /**
     * 删除系统常量
     * @param conditions
     * @return
     */
    @PostMapping("/removeSystemConstant")
    public ResponseBean<?> removeSystemConstant(@RequestBody Map<String,Object> conditions){
        return ResponseHelper.ok(customSystemService.removeSystemConstant(conditions));
    }

    /**
     * 角色设置自定义权限树形结构返回
     * @param type
     * @param queryValue
     * @return
     */
    @GetMapping("/querySystemConstantTree")
    public ResponseBean<?> querySystemConstantTree(@RequestParam(name="type",required = false) String type,
                                                   @RequestParam(name="queryValue",required = false) Object queryValue){
        return ResponseHelper.ok(customSystemService.querySystemConstantTree(type,queryValue));
    }
    /**
     * 查询级联查询菜单控制权限
     */
    @GetMapping("/queryCascadingMenuPermissions")
    public ResponseBean<?> queryCascadingMenuPermissions(){
        return ResponseHelper.ok(customSystemService.queryCascadingMenuPermissions());
    }
    /*-------------------------------------------------------角色自定义查看数据权限功能---------------------------------------------------------*/

    /**
     * 查询所有实体
     * @return
     */
    @GetMapping("/getEntitySet")
    public ResponseBean<?> getEntitySet(){
        Collection<Entity> entitySet = EntityHelper.getEntitySet("NOT_APP");

        List<Entity> filterEntitySet  = entitySet.stream()
                .filter(entity -> !SystemEntities.isInternalEntity(entity.getName()))
                .collect(Collectors.toList());
/*        Collectors.groupingBy(
                entity -> Optional.ofNullable(entity.getTags()).orElse("未知标签"),
                Collectors.toList()*/
/*        List<Map<String, Object>> treeData = new ArrayList<>();

        for (Map.Entry<String, List<Entity>> entry : filterEntitySet.entrySet()) {
            Map<String, Object> parent = new HashMap<>();
            parent.put("tagName", entry.getKey()); // tag 名称作为父节点名称
            parent.put("children", entry.getValue());
            treeData.add(parent);
        }*/
        return ResponseHelper.ok(filterEntitySet);
    }
    /**
     * 查询实体定义权限
     * @param entityName
     * @param scopeName
     */
    @GetMapping("/queryEntityCustomPermissions")
    public ResponseBean<?> queryEntityCustomPermissions(@RequestParam(name="entityName") String entityName,
                                        @RequestParam(name="scopeName",required = false) String scopeName){
        return ResponseHelper.ok(customSystemService.queryEntityCustomPermissions(entityName, scopeName));
    }

    /**
     * 新增或修改实体定义权限
     * @param data
     * @return
     */
    @PostMapping("/saveOrUpdateEntityCustomPermissions")
    public ResponseBean<?> saveOrUpdateEntityCustomPermissions(@RequestBody Map<String,Object> data){
        return ResponseHelper.ok(customSystemService.saveOrUpdateEntityCustomPermissions(data));
    }
    /**
     * 查询新增或修改实体定义权限表单选项值
     */
    @GetMapping("/queryPermissionsOptions")
    public ResponseBean<?> queryPermissionsOptions(){
        return ResponseHelper.ok(customSystemService.queryPermissionsOptions());
    }

    /**
     * 删除实体定义权限
     * @param rolePermissionsId
     * @return
     */
    @PostMapping("removeEntityCustomPermissions")
    public ResponseBean<?> removeEntityCustomPermissions(@RequestBody Map<String,Object> rolePermissionsId){
        return ResponseHelper.ok(customSystemService.removeEntityCustomPermissions(rolePermissionsId));
    }
    /**
     * 查询 实体查询权限
     * @param type
     * @param queryValue
     * @return
     */
    @GetMapping("/queryEntityQueryAuthority")
    public ResponseBean<?> queryEntityQueryAuthority(@RequestParam(name="roleId",required = false) String roleId,
                                                     @RequestParam(name="type",required = false) String type,
                                                     @RequestParam(name="queryValue",required = false) Object queryValue){
        return ResponseHelper.ok(customSystemService.queryEntityQueryAuthority(roleId,type,queryValue));
    }
    /**
     * 保存 实体查询权限
     * @param entityQueryAuthorityData
     * @return
     */
    @PostMapping("/saveEntityQueryAuthority")
    public ResponseBean<?> saveEntityQueryAuthority(@RequestBody Map<String,Object> entityQueryAuthorityData) throws JsonProcessingException {
        return ResponseHelper.ok(customSystemService.saveEntityQueryAuthority(entityQueryAuthorityData));
    }
    /**
     * 批量修改密码
     * @param data
     * @return
     */
    @PostMapping("/batchPasswordModification")
    public ResponseBean<?> batchPasswordModification(@RequestBody Map<String,Object> data) {
        return ResponseHelper.ok(userService.batchPasswordModification(data));
    }

    /**
     *  通过部门Id查询主体单位及科室
     * @param isUnit true返回单位id false返回部门id
     * @param department
     * @return
     */
    @GetMapping("/queryTheMainUnitsAndDepartmentsByDepartment")
    public ResponseBean<?> queryTheMainUnitsAndDepartmentsByDepartment(@RequestParam(name="isUnit",defaultValue = "true") Boolean isUnit,
                                                                       @RequestParam(name="department") String department){
        return ResponseHelper.ok(customSystemService.queryTheMainUnitsAndDepartmentsByDepartment(isUnit,ID.valueOf(department)));
    }

    /**
     * 通过部门id查询该关联单位下所有的用户详情id
     * @param department
     * @return
     */
    @GetMapping("/queryUserDetailsByDepartmentId")
    public ResponseBean<?> queryUserDetailsByDepartmentId(@RequestParam(name="department") String department){
        return ResponseHelper.ok(userService.queryUserDetailsByDepartmentId(department));
    }

    /**
     * 查询指定单位下所有单位
     * @param unitId
     * @return
     */
    @GetMapping("/getChildrenUnit")
    public ResponseBean<?> getChildrenUnit(@RequestParam(name="unitId") String unitId){
        return ResponseHelper.ok(customSystemService.getChildrenUnit(unitId));
    }







}
