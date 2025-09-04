package cn.granitech.business.service;

import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import com.alibaba.excel.util.StringUtils;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Expression;
import org.apache.poi.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2023/8/9 16:15
 * @Version: 1.0
 */

@Service
public class FormulaService extends BaseService {

    /**
     * 执行计算公式并返回结果
     * @param entityRecord 实体记录
     * @param formula 计算公式表达式
     * @return 公式计算结果
     */
    public Object execute(EntityRecord entityRecord, String formula) {
        //Expression compiledExp = AviatorEvaluator.compile(formula);
        //return compiledExp.execute(variables);

        List<String> fieldNameList = getFieldNameList(formula);
        Map<String, Object> variables = new HashMap<String, Object>();
        Entity entity = entityRecord.getEntity();
        for (String fieldName : fieldNameList) {
            if (entity.containsField(fieldName)) {
                variables.put(fieldName, entityRecord.getFieldValue(fieldName));
            }
        }
        return AviatorEvaluator.execute(formula, variables);
    }

    private List<String> getFieldNameList(String formula) {
        List<String> resultList = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\w*");
        Matcher matcher = pattern.matcher(formula);
        while (matcher.find()) {
            String foundGroup = matcher.group();
            if (!StringUtils.isEmpty(foundGroup)) {
                resultList.add(foundGroup);
            }
        }

        return resultList;
    }

}
