package cn.granitech.util.aviator;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.DbHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Map;

/**
 * @description: 获取实体的AutoId
 * @author: liu gang
 * @create: 2024-3-29
 **/
public class getAutoIdFunction extends AbstractFunction {


    @Override
    public AviatorObject call(Map<String, Object> env,
                              AviatorObject arg1) {
        ID id = (ID) FunctionUtils.getJavaObject(arg1,env);
        MetadataManager metadataManager = SpringHelper.getBean(PersistenceManager.class).getMetadataManager();
        Entity entity = metadataManager.getEntity(id.getEntityCode());
        String querySql = "SELECT %s FROM %s WHERE %s = '%s'";
        querySql = String.format(querySql
                ,DbHelper.getQuotedIdentifier("autoId")
                ,DbHelper.getQuotedIdentifier(entity.getPhysicalName())
                ,DbHelper.getQuotedIdentifier(entity.getIdField().getPhysicalName())
                ,id);

        CrudService crudService = SpringHelper.getBean(CrudService.class);
        Map<String, Object> map = crudService.queryMapBySql(querySql);
        if(map==null || !map.containsKey("autoId")){
            return AviatorDouble.valueOf(null);
        }
        return AviatorDouble.valueOf(map.get("autoId"));
    }

    public String getName() {
        return "getAutoId";
    }

}
