package cn.granitech.business.service;

import cn.granitech.util.FilterHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobPositionService extends BaseService {

    /**
     * 查询部门
     *
     * @param search
     * @return
     */
    public List<EntityRecord> listJobPosition(String search,String filterSql) {
        String filter = String.format(" [jobTitle] like '%%%s%%' ", StringUtils.isNotBlank(search) ? search : "");
        filter = FilterHelper.joinFilters(FilterHelper.AND,filter,filterSql);
        return queryListRecord("JobPosition", filter, null, null, null);
    }
}
