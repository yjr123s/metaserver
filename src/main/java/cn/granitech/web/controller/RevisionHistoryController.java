package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.RevisionHistoryService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.vo.RevisionHistoryContentVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 历史记录
 *
 * @Author Kan XiangGui
 * @Date 2023/8/3
 * @Description
 */
@RestController
@RequestMapping("/revisionHistory")
public class RevisionHistoryController {

    @Resource
    RevisionHistoryService revisionHistoryService;

    /**
     * 获取历史记录详情
     *
     * @param revisionHistoryId 历史记录ID
     * @return
     */
    @GetMapping("/detailsById")
    @SystemRight(SystemRightEnum.RECYCLE_HISTORY_MANAGE)
    public ResponseBean<List<RevisionHistoryContentVO>> detailsById(@RequestParam("revisionHistoryId") ID revisionHistoryId) {
        return ResponseHelper.ok(revisionHistoryService.detailsById(revisionHistoryId));
    }

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.RECYCLE_HISTORY_MANAGE)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.RevisionHistory);
        return new ResponseBean<>(200, null, "success", revisionHistoryService.queryListMap(requestBody));
    }


    /**
     * 查询指定记录的修改历史
     *
     * @return
     */
    @RequestMapping("/queryByRecordId")
    public ResponseBean<ListQueryResult> queryByRecordId(String recordId, @RequestParam(defaultValue = "1") Integer pageNo,
                                                         @RequestParam(defaultValue = "20") Integer pageSize) {
        return new ResponseBean<>(200, null, "success", revisionHistoryService.queryByRecordId(ID.valueOf(recordId), pageNo, pageSize));
    }

}
