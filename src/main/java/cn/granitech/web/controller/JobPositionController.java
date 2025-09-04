package cn.granitech.web.controller;

import cn.granitech.business.query.SqlInjectionHelper;
import cn.granitech.business.service.JobPositionService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 岗位
 */
@RestController
@RequestMapping("/job")
public class JobPositionController {


    @Resource
    JobPositionService jobPositionService;

    /**
     * 获取团队信息
     *
     * @param search
     * @return
     */
    @RequestMapping("/listJobPosition")
    public ResponseBean<List<Map<String, Object>>> listJobPosition(@RequestParam(required = false) String search,@RequestBody(required = false) ListQueryRequestBody requestBody) {
        //检查查询文本是否可能含有sql注入问题
        SqlInjectionHelper.checkSearchTextHasSqlInjection(search);

        List<Map<String, Object>> resultList = new ArrayList<>();
        //借用ListQueryRequestBody获取参数，只是用ListQueryRequestBody中筛选相关部分
        String filterSql = null;
        if(requestBody != null){
            requestBody.setMainEntity(SystemEntities.Team);
            filterSql = requestBody.querySchema().getFilter();
        }
        List<EntityRecord> jobPositionList = jobPositionService.listJobPosition(search,filterSql);
        for (EntityRecord record : jobPositionList) {
            resultList.add(record.getValuesMap());
        }
        return ResponseHelper.ok(resultList);
    }


}
