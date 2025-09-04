package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.FilterHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.FormQueryResult;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author KanXiangGui
 * @Date 2023/9/22
 * @Description
 */
@Service
public class TeamService extends BaseService {
    public static final String TEAM_ID = "teamId";
    public static final String TEAM_NAME = "teamName";

    @Resource
    UserService userService;


    private final Map<ID, EntityRecord> teamCache = new LinkedHashMap<>();

    /**
     * 添加团队
     *
     * @param dataMap
     */
    public FormQueryResult saveTeam(String entityName, String recordId, Map<String, Object> dataMap) {
        ID teamId = StrUtil.isNotBlank(recordId) ? ID.valueOf(recordId) : null;

        String teamName = (String) dataMap.get(TEAM_NAME);
        if (isTeamNameAlreadyExists(teamName, teamId)) {
            throw new ServiceException("存在相同的团队名称:%s", teamName);
        }

        ID newTeamId = saveOrUpdateRecord(entityName, teamId, dataMap);
        loadTeamCache();

        EntityRecord teamRecord = queryRecordById(newTeamId);
        return new FormQueryResult(null, null, teamRecord, null, null);
    }

    /**
     * 校验是否存在相同的部门名称
     *
     * @param teamName
     * @return
     */
    private boolean isTeamNameAlreadyExists(String teamName, ID teamId) {
        for (EntityRecord value : teamCache.values()) {
            String fieldValue = value.getFieldValue(TEAM_NAME);
            if (fieldValue.equals(teamName)) {
                //校验修改对象是否是当前对象
                if (teamId == null || !value.id().equals(teamId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 删除团队
     *
     * @return
     */
    public void delTeam(ID teamId) {
        //所有团队人员
        List<EntityRecord> teamUser = userService.getTeamOrRoleUser(teamId);
        //删除团队人员
        for (EntityRecord entityRecord : teamUser) {
            userService.updateTeamOrRoleUser(teamId, entityRecord.id(), false);
        }
        deleteRecord(teamId);
        userService.reloadCache();
        loadTeamCache();
    }

    /**
     * 查询部门名称
     *
     * @param teamId 部门Id
     * @return
     */
    public String getTeamNameById(ID teamId) {
        if (ArrayUtil.isEmpty(teamCache)) {
            loadTeamCache();
        }
        if (teamCache.containsKey(teamId)) {
            return teamCache.get(teamId).getFieldValue(TEAM_NAME);
        }

        return null;
    }

    /**
     * 查询部门
     *
     * @param search
     * @return
     */
    public List<EntityRecord> listTeam(String search,String filterSql) {
        String filter = String.format(" [disabled]=0 and [teamName] like '%%%s%%' ", StringUtils.isNotBlank(search) ? search : "");
        filter = FilterHelper.joinFilters(FilterHelper.AND,filter,filterSql);
        return queryListRecord(SystemEntities.Team, filter, null, null, null, TEAM_ID, TEAM_NAME);
    }

    /**
     * 加载团队缓存
     */
    private void loadTeamCache() {
        List<EntityRecord> teamList = queryListRecord(SystemEntities.Team, null, null, null, null);
        teamCache.clear();
        for (EntityRecord team : teamList) {
            ID teamId = team.getFieldValue(TEAM_ID);
            teamCache.put(teamId, team);
        }
    }

}
