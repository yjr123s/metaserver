package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.RecordQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @Author lg
 * @Date 2023/9/15 16:48
 * @Description: TODO
 */
@Service
public class RecycleBinService extends BaseService {


    @Resource
    PersistenceManager pm;

    @Resource
    CallerContext callerContext;


    /**
     * 恢复数据
     * @param recordId
     */
    @Transactional
    public void restore(ID recordId) {
        //TODO 校验数据是否可以恢复
        //TODO 1. 单选项可能被删  2. 唯一字段是否重复
        RecordQuery recordQuery = pm.createRecordQuery();
        EntityRecord recycleBin = recordQuery.queryOne("RecycleBin", String.format(" entityId = '%s' AND restoreBy IS NULL", recordId.getId())
                , null, null, "recycleBinId", "detailEntityIds");
        if (recycleBin == null) {
            return;
        }
        String detailEntityIds = recycleBin.getFieldValue("detailEntityIds");
        if (StringUtils.isNotBlank(detailEntityIds)) {
            String[] ids = detailEntityIds.split(",");
            for (String id : ids) {
                //TODO 校验数据是否可以恢复
                pm.restore(ID.valueOf(id));
            }
        }
        pm.restore(recordId);

        recycleBin.setFieldValue("restoreBy", ID.valueOf(callerContext.getCallerId()));
        recycleBin.setFieldValue("restoreOn", new Date());
        pm.update(recycleBin);
    }

}
