package cn.granitech.web.controller;

import cn.granitech.business.query.SqlInjectionHelper;
import cn.granitech.business.service.TeamService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 团队
 *
 * @Author KanXiangGui
 * @Date 2023/9/22
 * @Description
 */
@RestController
@RequestMapping("/team")
public class TeamController {

    @Resource
    TeamService teamService;

    /**
     * 新增、修改团队
     *
     * @return
     */
    @RequestMapping("/saveTeam")
    public ResponseBean saveTeam(@RequestParam("entity") String entityName,
                                @RequestParam(value = "id", required = false) String recordId,
                                @RequestBody Map<String, Object> dataMap) {
        FormQueryResult formQueryResult = teamService.saveTeam(entityName,recordId,dataMap);
        return ResponseHelper.ok(formQueryResult);
    }

    /**
     * 获取团队信息
     *
     * @param search
     * @return
     */
    @RequestMapping("/listTeam")
    public ResponseBean<List<Map<String, Object>>> listUser(@RequestParam(required = false) String search,@RequestBody(required = false) ListQueryRequestBody requestBody) {
        //检查查询文本是否可能含有sql注入问题
        SqlInjectionHelper.checkSearchTextHasSqlInjection(search);

        List<Map<String, Object>> resultList = new ArrayList<>();
        //借用ListQueryRequestBody获取参数，只是用ListQueryRequestBody中筛选相关部分
        String filterSql = null;
        if(requestBody != null){
            requestBody.setMainEntity(SystemEntities.Team);
            filterSql = requestBody.querySchema().getFilter();
        }
        List<EntityRecord> teamList = teamService.listTeam(search,filterSql);
        for (EntityRecord userRecord : teamList) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put(TeamService.TEAM_ID, userRecord.getFieldValue(TeamService.TEAM_ID).toString());
            userMap.put(TeamService.TEAM_NAME, userRecord.getFieldValue(TeamService.TEAM_NAME));
            resultList.add(userMap);
        }
        return ResponseHelper.ok(resultList);
    }

    /**
     * 删除团队
     *
     * @return
     */
    @RequestMapping("/delTeam")
    public ResponseBean delTeam(@RequestParam(value = "teamId") ID teamId) {
        teamService.delTeam(teamId);
        return ResponseHelper.ok();
    }

}
