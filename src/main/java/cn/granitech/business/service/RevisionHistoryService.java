package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.JsonHelper;
import cn.granitech.util.MetadataHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.exception.InvalidFieldException;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.RevisionHistoryContent;
import cn.granitech.web.pojo.vo.RevisionHistoryContentVO;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Kan XiangGui
 * @Date 2023/8/3
 * @Description
 */
@Service
public class RevisionHistoryService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    final public static String HIS_ENTITY_CODE = "entityCode";
    final public static String HIS_ENTITY_ID = "entityId";
    final public static String HIS_REVISION_TYPE = "revisionType";
    final public static String HIS_REVISION_CONTENT = "revisionContent";
    final public static String HIS_REVISION_BY = "revisionBy";
    final public static String HIS_REVISION_ON = "revisionOn";
    /**
     * 数据更新
     */
    final public static int REVISION_TYPE_UPDATE = 1;
    /**
     * 审批通过
     */
    final public static int REVISION_TYPE_SUCCESS = 2;
    /**
     * 审批驳回
     */
    final public static int REVISION_TYPE_BACK = 3;
    /**
     * 审批撤销
     */
    final public static int REVISION_TYPE_REVOCATION = 4;
    /**
     * 分配
     */
    final public static int REVISION_TYPE_ALLOCATION = 5;

    @Resource
    PersistenceManager pm;

    @Resource
    CallerContext callerContext;

    @Resource
    CrudService crudService;

    public List<RevisionHistoryContentVO> detailsById(ID revisionHistoryId) {
        List<RevisionHistoryContentVO> contentVOList = new ArrayList<>();
        EntityRecord entityRecord = super.queryRecordById(revisionHistoryId);

        Integer entityCode = entityRecord.getFieldValue(HIS_ENTITY_CODE);
        Entity entity = pm.getMetadataManager().getEntity(entityCode);

        String revisionContent = entityRecord.getFieldValue(HIS_REVISION_CONTENT);
        if (StrUtil.isEmpty(revisionContent)) {
            return contentVOList;
        }
        List<RevisionHistoryContent> historyContentList = JsonHelper.readJsonValue(revisionContent, new TypeReference<List<RevisionHistoryContent>>() {
        });

        for (RevisionHistoryContent historyContent : historyContentList) {
            String fldName = historyContent.getFileId();
            if (!entity.containsField(fldName)) {
                continue;
            }
            Field field = entity.getField(fldName);
            try {
                RevisionHistoryContentVO contentVO = new RevisionHistoryContentVO();
                //引用类型
                if ((field.getType() == FieldTypes.REFERENCE) || (field.getType() == FieldTypes.ANYREFERENCE)) {
                    IDName beforeName = crudService.getIDName((String) historyContent.getBefore());
                    contentVO.setBefore(beforeName == null ? "" : beforeName.getName());
                    IDName afterName = crudService.getIDName((String) historyContent.getAfter());
                    contentVO.setAfter(afterName == null ? "" : afterName.getName());
                    //多引用
                } else if (field.getType() == FieldTypes.REFERENCELIST) {
                    List<String> beforeList = (List<String>) historyContent.getBefore();
                    if(beforeList == null){
                        contentVO.setBefore("");
                    }else{
                        String beforeStr = beforeList.stream().map(id -> crudService.getIDName(id).getName()).collect(Collectors.joining(", "));
                        contentVO.setBefore(beforeStr);
                    }
                    List<String> afterList = (List<String>) historyContent.getAfter();
                    if(afterList == null){
                        contentVO.setAfter("");
                    }else{
                        String afterStr = afterList.stream().map(id -> crudService.getIDName(id).getName()).collect(Collectors.joining(", "));
                        contentVO.setAfter(afterStr);
                    }
                } else {
                    contentVO.setBefore(historyContent.getBefore());
                    contentVO.setAfter(historyContent.getAfter());
                }
                contentVO.setLabel(entity.getField(fldName).getLabel());
                contentVOList.add(contentVO);
            } catch (InvalidFieldException e) {
                log.error("修改历史映射失败，字段={}", fldName);
            }
        }
        return contentVOList;

    }

    /**
     * 流程变更记录保存
     *
     * @param recordId 记录Id
     * @param isBack   是否驳回
     */
    public void insertApprovalHistory(ID recordId, Boolean isBack) {
        int revisionType = REVISION_TYPE_REVOCATION;
        //为空时为撤销类型
        if (isBack != null) {
            revisionType = isBack ? REVISION_TYPE_BACK : REVISION_TYPE_SUCCESS;
        }
        //保存审核历史记录
        saveRevisionHistoryRecord(recordId, revisionType, null);
    }


    /**
     * 数据更新加入历史记录
     *
     * @param recordId     更新数据的Id
     * @param revisionType 更新类型
     * @return
     */
    public void recordHistory(ID recordId, Integer revisionType, Map<String, Object> oldData, Map<String, Object> newData) {
        int entityCode = recordId.getEntityCode();
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        //是否跳过历史记录（用户、部门、团队要特殊处理）
        boolean isSkipSave = SystemEntities.isSystemEntity(entity.getName()) &&
                (entityCode != SystemEntityCodes.USER_CODE && entityCode != SystemEntityCodes.DEPARTMENT_CODE
                        && entityCode != SystemEntityCodes.TEAM_CODE);
        if (isSkipSave) {
            return;
        }
        List<RevisionHistoryContent> contentList = new ArrayList<>();
        for (String key : oldData.keySet()) {
            //忽略字段
            if (MetadataHelper.isIgnoreField(entity.getField(key))) {
                continue;
            }
            if (newData.containsKey(key)) {
                Object oldValue = oldData.get(key);
                Object newValue = newData.get(key);
                if (!Objects.equals(oldValue, newValue)) {
                    RevisionHistoryContent content = new RevisionHistoryContent();
                    content.setFileId(key);
                    content.setBefore(oldValue);
                    content.setAfter(newValue);
                    contentList.add(content);
                }
            }
        }
        if (!CollectionUtils.isEmpty(contentList)) {
            saveRevisionHistoryRecord(recordId, revisionType, JsonHelper.writeObjectAsString(contentList));
        }
    }

    /**
     * 保存历史记录
     */
    private void saveRevisionHistoryRecord(ID recordId, Integer revisionType, String content) {
        EntityRecord revisionHistory = pm.newRecord(SystemEntities.RevisionHistory);
        revisionHistory.setFieldValue(HIS_ENTITY_CODE, recordId.getEntityCode());
        revisionHistory.setFieldValue(HIS_ENTITY_ID, recordId);
        revisionHistory.setFieldValue(HIS_REVISION_TYPE, revisionType);
        revisionHistory.setFieldValue(HIS_REVISION_CONTENT, content);
        revisionHistory.setFieldValue(HIS_REVISION_BY, ID.valueOf(callerContext.getCallerId()));
        revisionHistory.setFieldValue(HIS_REVISION_ON, new java.util.Date());
        pm.insert(revisionHistory);
    }


    /**
     * 查询指定记录的修改历史
     * @return
     */
    public ListQueryResult queryByRecordId(ID recordId,Integer pageNo,Integer pageSize) {
        EntityRecord record = queryRecordById(recordId);
        if(!callerContext.checkQueryRight(record)){
            throw new ServiceException("当前登录用户权限不足");
        }
        Entity entity = EntityHelper.getEntity(SystemEntities.RevisionHistory);
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entity.getName());
        querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        querySchema.setFilter(String.format(" entityId = '%s' AND revisionType = 1 ",recordId.getId()));
        Pagination pagination =new Pagination(pageNo,pageSize);
        List<Map<String, Object>> resultList = super.queryListMap(querySchema, pagination);
        ListQueryResult queryResult = new ListQueryResult();
        queryResult.setDataList(resultList);
        queryResult.setPagination(pagination);
        return queryResult;
    }
}
