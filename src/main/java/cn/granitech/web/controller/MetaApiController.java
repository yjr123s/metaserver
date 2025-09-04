package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.aop.annotation.VisitLimit;
import cn.granitech.business.service.DepartmentService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author KanXiangGui
 * @Date 2023/10/7
 * @Description
 */
@RestController
@RequestMapping("/metaApi")
public class MetaApiController extends BaseController {

    @Resource
    CrudController crudController;

    @Resource
    UserService userService;

    @Resource
    DepartmentService departmentService;

    @Resource
    SystemManagerController systemManagerController;


    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @VisitLimit(limit = 50, sec = 1)
    @PostMapping("/listQuery")
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        return crudController.queryListMap(requestBody);
    }

    /**
     * 根据id查询数据
     *
     * @return
     */
    @VisitLimit(limit = 50, sec = 1)
    @GetMapping("/queryById")
    public ResponseBean<Map<String, Object>> queryById(String recordId, String fieldNames) {
        return crudController.queryById(recordId, fieldNames,null);
    }

    /**
     * 保存、更新实体接口
     *
     * @param entityName 实体类名称
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/saveRecord")
    public ResponseBean<FormQueryResult> saveRecord(String entityName, String recordId, @RequestBody Map<String, Object> dataMap) {
        return crudController.saveRecord(entityName, recordId, dataMap);
    }

    /**
     * 删除实体数据接口
     *
     * @param param
     * @return
     */
    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/deleteRecord")
    public ResponseBean deleteRecord(@RequestBody BatchOperation param) {
        return crudController.deleteRecord(param);
    }


    /**
     * 获取登录Token
     * @param userId 用户ID,非必填
     * @return
     */
    @VisitLimit(limit = 20, sec = 1)
    @GetMapping("/getLoginToken")
    public ResponseBean<String> getLoginToken(@RequestParam(required = false) String userId) {
        return ResponseHelper.ok(userService.getLoginToken(userId));
    }



    /**
     * 保存、更新部门接口
     *
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/saveDepartment")
    public ResponseBean<FormQueryResult> saveDepartment(String recordId, @RequestBody Map<String, Object> dataMap) {
        return ResponseHelper.ok(departmentService.saveDepartment(SystemEntities.Department, recordId, dataMap));
    }



    /**
     * 保存、更新用户接口
     *
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/saveUser")
    public ResponseBean<FormQueryResult> saveUser(String recordId, @RequestBody Map<String, Object> dataMap) {
        return ResponseHelper.ok(userService.saveUser(SystemEntities.User, recordId, dataMap));
    }


    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/saveOptionItems")
    public ResponseBean<Boolean> saveOptionItems(@RequestParam("entity") String entityName,
                                                 @RequestParam("field") String fieldName,
                                                 @RequestBody List<Map<String, Object>> optionItems) {
        return systemManagerController.saveOptionItems(entityName, fieldName, optionItems);
    }


    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/getOptionItems")
    public ResponseBean<List<Map<String, Object>>> getOptionItems(@RequestParam("entity") String entityName,
                                                                  @RequestParam("field") String fieldName) {
        return systemManagerController.getOptionItems(entityName, fieldName);
    }


    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/getTagItems")
    public ResponseBean<List<Map<String, Object>>> getTagItems(@RequestParam("entity") String entityName,
                                                               @RequestParam("field") String fieldName) {
        return systemManagerController.getTagItems(entityName, fieldName);
    }


    @VisitLimit(limit = 20, sec = 1)
    @RequestMapping("/saveTagItems")
    public ResponseBean<Boolean> saveTagItems(@RequestParam("entity") String entityName,
                                              @RequestParam("field") String fieldName,
                                              @RequestBody List<Map<String, Object>> tagItems) {
        return systemManagerController.saveTagItems(entityName, fieldName, tagItems);
    }
}
