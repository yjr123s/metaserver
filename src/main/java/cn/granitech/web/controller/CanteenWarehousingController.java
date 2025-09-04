package cn.granitech.web.controller;

import cn.granitech.business.service.CanteenWarehousingService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 食堂管理
 */
@RestController
@RequestMapping("/canteenWarehousing")
public class CanteenWarehousingController {
    @Autowired
    private CanteenWarehousingService canteenWarehousingService;
    @Resource
    private UserController userController;
    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    @RequestMapping(value = "/receiptDetails", method = RequestMethod.GET)
    public ResponseBean receiptDetails(@RequestParam Map<String, Object> conditions) {
        return ResponseHelper.ok(canteenWarehousingService.receiptDetails(conditions));
    }

    /**
     * 查询菜谱请情况
     *
     * @param conditions
     * @return
     */
    @RequestMapping(value = "/selectCurrentMenu", method = RequestMethod.POST)
    public ResponseBean selectCurrentMenu(@RequestBody Map<String, Object> conditions) {
//        ResponseBean<Map<String, Object>> responseBean = userController.getLoginUser(null, request);
//        Map<String, Object> data = responseBean.getData();

        return ResponseHelper.ok(canteenWarehousingService.selectCurrentMenu(conditions));
    }


    /**
     * @param conditions
     * @return
     */

    @RequestMapping(value = "/addLikeMenu", method = RequestMethod.POST)
    public ResponseBean addLikeMenu(@RequestBody Map<String, Object> conditions, HttpServletRequest request) {
        //获取当前登录用户信息的userId
        //获取当前登录用户信息的userId
        ID userId = callerContext.getCallerID();
        canteenWarehousingService.addLikeMenu(conditions, userId);
        return ResponseHelper.ok();

    }


    /**
     * 查询所有菜谱模板数据
     *
     * @return
     */
    @RequestMapping(value = "getAllRecipeTemplate", method = RequestMethod.GET)
    public ResponseBean getAllRecipeTemplate() {
        List<Map<String, Object>> result = canteenWarehousingService.getAllRecipeTemplate();
        List<Map<String,Object>>newResult = new ArrayList<>();
        //进行数据的封装，将相同templateName的数据进行合并
        if(!ObjectUtil.isEmpty(result)){
            Set<String> templateNames = result.stream().map(r -> (String)(r.get("templateName"))).collect((Collectors.toSet()));

            for(String templateName : templateNames){
                Map<String,Object>m=new HashMap<>(2);
                List<Map<String, Object>> list
                        = result.stream().filter(r -> templateName.equals(r.get("templateName"))).collect(Collectors.toList());
                m.put("templateName",templateName);
                m.put("childList",list);
                newResult.add(m);
            }
        }

        return ResponseHelper.ok(newResult);
    }


    /**
     * 按照模板导入一周菜谱数据
     *
     * @return
     */
    @RequestMapping(value = "addTemplateDate", method = RequestMethod.POST)
    public ResponseBean addTemplateDate(@RequestBody List<Map<String,Object>> data) {

        canteenWarehousingService.addTemplateDate(data);
        return ResponseHelper.ok();
    }
}
