package cn.granitech.web.controller;

import cn.granitech.business.service.NotificationService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.filter.FilterItem;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/7/20 11:15
 * @Description: 消息中心
 */
@RestController
@RequestMapping("/note")
public class NotificationController {

    @Resource
    NotificationService notificationService;

    @Resource
    CallerContext callerContext;

    @Resource
    PersistenceManager pm;


    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.Notification);

        //只能查询本人消息
        List<FilterItem> filterItemList = new ArrayList<>();
        filterItemList.add(new FilterItem("toUser","EQ",callerContext.getCallerId()));
        requestBody.setAdvFilter(new Filter("AND",filterItemList));
        ListQueryResult listQueryResult = notificationService.queryListMap(requestBody);

        setEntityName(listQueryResult.getDataList());
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }


    /**
     * 给消息list增加EntityName
     * @param list
     */
    private void setEntityName(List<Map<String, Object>> list) {
        for (Map<String, Object> map : list) {
            IDName record = (IDName)map.get("relatedRecord");
            Entity entity = pm.getMetadataManager().getEntity(record.getId().getEntityCode());
            map.put("entityName",entity.getName());
        }
    }

    /**
     * 获取当前用户消息
     * @return
     */
    @GetMapping("/query")
    public ResponseBean<List<Map<String, Object>>> queryNotification(@RequestParam(required = false)Boolean unread){
        List<Map<String, Object>> maps = notificationService.queryNotification(unread);
        setEntityName(maps);
        return ResponseHelper.ok(maps);
    }

    /**
     * 获取当前用户未读消息数量
     * @return
     */
    @GetMapping("/queryCount")
    public ResponseBean<Integer> queryNoteCount(){
        int count = notificationService.queryNoteCount();
        return ResponseHelper.ok(count);
    }

    /**
     * 阅读消息
     * @param notificationId 信息id
     * @return
     */
    @RequestMapping("/read")
    public ResponseBean read(@RequestParam("id") String notificationId){
        notificationService.read(notificationId);
        return ResponseHelper.ok();
    }

    /**
     * 全部已读
     * @return
     */
    @RequestMapping("/readAll")
    public ResponseBean readAll(){
        notificationService.readAll();
        return ResponseHelper.ok();
    }


    /**
     * 查询对外通知渠道状态
     * @return
     */
    @RequestMapping("/querySendState")
    public ResponseBean<Map<String, Boolean>> querySendState(){
        Map<String, Boolean> resultMap = new HashMap<>();
        resultMap.put("smsState",notificationService.checkSMSState());
        resultMap.put("emailState",notificationService.checkEmailState());
        resultMap.put("dingState",notificationService.checkDingState());
        resultMap.put("wxWorkState",notificationService.checkWxWorkState());
        return ResponseHelper.ok(resultMap);
    }



}
