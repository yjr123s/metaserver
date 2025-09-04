package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.RecycleBinService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/9/15 16:45
 * @Description: 回收站
 */
@RestController
@RequestMapping("/rb")
public class RecycleBinController {


    @Resource
    RecycleBinService recycleBinService;


    /**
     * 恢复实体数据接口
     *
     * @param recordId 实体类ID
     * @return
     */
    @RequestMapping("/restore")
    @SystemRight(SystemRightEnum.RECYCLE_BIN_MANAGE)
    public ResponseBean restore(@RequestParam("id") String recordId) {
        recycleBinService.restore(ID.valueOf(recordId));
        return ResponseHelper.ok("success");
    }

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.RECYCLE_BIN_MANAGE)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.RecycleBin);
        return new ResponseBean<>(200, null, "success", recycleBinService.queryListMap(requestBody));
    }




}
