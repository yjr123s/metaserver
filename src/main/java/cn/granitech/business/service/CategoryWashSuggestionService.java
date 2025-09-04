package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.collection.CollUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 品种洗涤建议服务
 *
 * @Author Yjr
 * @Date 2025/8/14 17:00
 */
@Service
public class CategoryWashSuggestionService {
     @Autowired
    private CrudService crudService;

    /**
     * 根据品类ID获取品类洗涤建议
     * @param categoryId
     * @return
     */
    public List<Map<String, Object>> getWashSuggestionByCategoryId(String categoryId) {
        String sql = "select tcws.c_zh_description as zhDescription,\n" +
                "       tcws.c_en_description as enDescription,\n" +
                "       tcws.c_car as car,\n" +
                "       tccs.c_symbol_id as symbolId,\n"+
                "       tcws.c_category as category\n"+
                "from t_clothing_category_symbols tccs\n" +
                "left join t_clothing_washing_symbols  tcws on tccs.c_symbol_id = tcws.clothing_washing_symbolsid\n" +
                "where tccs.isdeleted = 0 and tcws.isdeleted = 0 and tccs.c_category_id = '%s'";
        return crudService.queryListBySql(String.format(sql, categoryId));
    }

    /**
     * 批量添加品类洗涤建议
     * @param map 添加数据
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchAddCategoryWashSuggestion(Map<String, Object> map) {
        if (CollUtil.isEmpty( map)){
            throw new RuntimeException("没有数据添加");
        }
        if (map.get("categoryId")==null||map.get("symbolIdList")==null){
            throw new RuntimeException("数据异常");
        }

        List<String> symbolIdList = (List<String>) map.get("symbolIdList");
        String categoryId = map.get("categoryId").toString();

        //删除已有数据
        String countSql = "select clothing_category_symbolsid as id\n" +
                "from t_clothing_category_symbols\n" +
                "where isdeleted = 0\n" +
                "  and c_category_id = '"+categoryId+"'\n" ;
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        if (CollUtil.isNotEmpty(countList)){
            List<String> idList = countList.stream().filter(x -> x.get("id") != null).map(x -> x.get("id").toString()).collect(Collectors.toList());
            for (String id : idList) {
                crudService.delete(new ID(id));
            }
        }
        //批量添加洗涤建议
        for (String symbolId : symbolIdList) {
                EntityRecord entityRecord = crudService.newRecord("Clothing_category_symbols");
                entityRecord.setFieldValue("category_id", categoryId);
                entityRecord.setFieldValue("symbol_id", symbolId);
                entityRecord.setFieldValue("remark", map.get("remark"));
                crudService.saveOrUpdateRecord(null, entityRecord);

        }

    }
}
