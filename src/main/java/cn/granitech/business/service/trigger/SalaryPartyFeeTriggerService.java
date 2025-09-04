package cn.granitech.business.service.trigger;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.EntityManagerService;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.MoneyField;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.FieldViewModel;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class SalaryPartyFeeTriggerService {
    private Map<Integer,String> enumMap=new HashMap<>();
    private Map<String,String> symbolMap=new HashMap<>();
    {
        enumMap.put(1, "应发工资");
        enumMap.put(2, "扣发工资");
        enumMap.put(3, "党费");
        symbolMap.put("应发工资","+");
        symbolMap.put("扣发工资","-");
    }
    private final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private CrudService crudService;
    @Autowired
    private EntityManagerService entityManagerService;


    /**
     * 工资项目自动创建工资明细字段更新表单布局方法
     * @param recordId
     */
    public void createFieldAndUpdateForm(ID recordId){
        //查询新建完的数据
        EntityRecord entityRecord = crudService.queryById(recordId);
        Integer status=entityRecord.getFieldValue("status");//状态
        //1是发放 2是扣发 3是党费
        Integer withholding_type = entityRecord.getFieldValue("withholding_type");//扣缴类型
        Integer peoject_type = entityRecord.getFieldValue("peoject_type");//发放类型

        if ((status==2 || withholding_type==3
                ||withholding_type==4) && peoject_type==1){
            //禁用
            return;
        }
        String projectName = entityRecord.getFieldValue("project_name");//名称

        //转拼音 字段名称
        String projectNamePinyin = toPinyin(projectName);
        String withholdingTypeString = enumMap.get(withholding_type);
        //创建字段
        createField(projectName, projectNamePinyin);
        //修改表单配置
        updateFormConfig(withholding_type,withholdingTypeString, projectNamePinyin, projectName);
    }

    /**
     * 修改表单配置
     * @param withholdingTypeString
     * @param projectNamePinyin
     * @param projectName
     */
    public void updateFormConfig(Integer withholdingTypeInteger,String withholdingTypeString,String projectNamePinyin,String projectName){
        EntityRecord formLayoutEntityRecord = crudService.queryRecordById(ID.valueOf("0000008-55a978bd5c6549d280cce9b6798b38e3"));
        String layoutjson = formLayoutEntityRecord.getFieldValue("layoutJson");
        JSONObject jsonObject = JSON.parseObject(layoutjson);
        //最大部件
        JSONArray widgetList = jsonObject.getJSONArray("widgetList");
        for (int i = 0; i < widgetList.size(); i++) {
            JSONObject widget = widgetList.getJSONObject(i);
            JSONArray tabs = widget.getJSONArray("tabs");
            if (!CollectionUtils.isEmpty(tabs)){
                JSONObject jsonObject1 = tabs.getJSONObject(0).getJSONObject("options");
                if (jsonObject1!=null){
                    String label =String.valueOf( jsonObject1.get("label"));
                    //找到对应项
                    if (label.equals(withholdingTypeString)){
                        //获取对应部件
                        JSONArray widgetList1 = tabs.getJSONObject(0).getJSONArray("widgetList");
                        int insertIndex;//插入索引
                        if ("应发工资".equals(label)){
                            insertIndex=widgetList1.size() - 2;
                        }else{
                            insertIndex=widgetList1.size() - 1;
                        }

                        JSONObject lastWidget = widgetList1.getJSONObject(insertIndex);

                        JSONArray cols = lastWidget.getJSONArray("cols");
                        //判断行是否占满
                        if (cols.size()==2) {
                            if (cols.getJSONObject(1).getJSONArray("widgetList").size()>0){
                                //创建新行
                                JSONObject  original= widgetList1.getJSONObject(0);
                                JSONObject copyObject = JSON.parseObject(original.toJSONString());
                                JSONArray copyCols = copyObject.getJSONArray("cols");
                                JSONObject jsonObject2 = copyCols.getJSONObject(0);
                                JSONArray widgetList2 = jsonObject2.getJSONArray("widgetList");
                                JSONObject jsonObject3 = widgetList2.getJSONObject(0);
                                JSONObject options = jsonObject3.getJSONObject("options");
                                //修改属性值
                                options.put("name", projectNamePinyin);//字段
                                options.put("label",projectName+symbolMap.get(label)) ;//标签
                                int idRandom = 10000 + (int)(Math.random() * 90000);
                                jsonObject3.put("id", "number"+idRandom);
                                JSONObject options1 = jsonObject2.getJSONObject("options");
                                int gridColRandom = 100000 + (int)(Math.random() * 900000);
                                options1.put("name","gridCol"+gridColRandom);
                                int grid_col_Random = 100000 + (int)(Math.random() * 900000);
                                jsonObject2.put("id","grid-col-"+grid_col_Random);
                                copyCols.remove(1);
                                //添加
                                widgetList1.add(insertIndex+1,copyObject);
                            }else{
                                cols.remove(1);
                                addCols(cols, projectName, projectNamePinyin,label);
                            }
                        }else{
                            addCols(cols, projectName, projectNamePinyin,label);
                        }
                        break;

                    }
                }

            }
        }
        JSONObject formConfig = jsonObject.getJSONObject("formConfig");

        String onFormDataChange = formConfig.getString("onFormDataChange");

        boolean isAddToPayable = withholdingTypeInteger == 1;

        String updatedScript = injectFieldToOnFormDataChange(
                onFormDataChange,
                projectNamePinyin,
                isAddToPayable
        );

        formConfig.put("onFormDataChange", updatedScript);

// 更新 layoutJson
        String jsonString = JSON.toJSONString(jsonObject);
        formLayoutEntityRecord.setFieldValue("layoutJson", jsonString);
        crudService.updateRecord(formLayoutEntityRecord);
    }

    public void addCols(JSONArray cols,String projectName,String projectNamePinyin,String label){
        JSONObject original = cols.getJSONObject(0);
        JSONObject jsonObject2 = JSON.parseObject(original.toJSONString());
        JSONArray widgetList2 = jsonObject2.getJSONArray("widgetList");
        JSONObject jsonObject3 = widgetList2.getJSONObject(0);
        JSONObject options = jsonObject3.getJSONObject("options");
        //修改属性值
        options.put("name", projectNamePinyin);//字段
        options.put("label",projectName+symbolMap.get(label)) ;//标签
        int idRandom = 10000 + (int)(Math.random() * 90000);
        jsonObject3.put("id", "number"+idRandom);
        JSONObject options1 = jsonObject2.getJSONObject("options");
        int gridColRandom = 100000 + (int)(Math.random() * 900000);
        options1.put("name","gridCol"+gridColRandom);
        int grid_col_Random = 100000 + (int)(Math.random() * 900000);
        jsonObject2.put("id","grid-col-"+grid_col_Random);
        cols.add(jsonObject2);
    }
    //修改脚本
    public static String injectFieldToOnFormDataChange(
            String jsScript,
            String fieldVarName,  // 字段拼音变量名
            boolean isAddToPayable) { // 是否加到应发工资里

        String newFieldJS = "var " + fieldVarName + " = this.getWidgetRef('" + fieldVarName + "').getValue();\n";

        // 判断是否已存在，避免重复插入
        if (jsScript.contains("var " + fieldVarName)) {
            return jsScript; // 已存在直接返回
        }

        // 插入点
        String insertPoint = isAddToPayable ? "// 应发工资项" : "// 扣发工资项以及党费";
        int insertIndex = jsScript.indexOf(insertPoint);

        if (insertIndex == -1) {
            // 如果找不到插入点，默认插入到开头
            jsScript = newFieldJS + jsScript;
        } else {
            // 在插入点后插入新字段
            jsScript = jsScript.substring(0, insertIndex + insertPoint.length()) +
                    "\n" + newFieldJS +
                    jsScript.substring(insertIndex + insertPoint.length());
        }

        // 替换 payableAmount 或 totalDeductions 表达式
        String targetVar = isAddToPayable ? "var payableAmount =" : "var totalDeductions =";
        int varStart = jsScript.indexOf(targetVar);
        if (varStart != -1) {
            int endOfLine = jsScript.indexOf(";", varStart);
            if (endOfLine != -1) {
                String expr = jsScript.substring(varStart, endOfLine);
                // 提取原始表达式内容（去掉 var ... = 部分）
                String exprBody = expr.replaceFirst(".*?=", "").trim();
                // 新增字段
                String newExprBody = exprBody + " + " + fieldVarName;
                // 构造新的表达式
                String newExpr = expr.split("=")[0] + "= " + newExprBody + ";";
                // 替换回去
                jsScript = jsScript.replace(expr + ";", newExpr);
            }
        }

        return jsScript;
    }
    /**
     * 创建字段方法
     * @param projectName
     * @param projectNamePinyin
     */
    public void createField(String projectName,String projectNamePinyin){
        Field field=new Field();
        //字段类型
        FieldType fieldType=new MoneyField();
        field.setName(projectNamePinyin);
        field.setLabel(projectName);
        field.setType(fieldType);
        field.setPhysicalName("c_" + field.getName());
        field.setNullable(true);//不是必填
        field.setCreatable(true);
        Map<String,String> extraAttr=new HashMap<>();
        extraAttr.put("onlyUpdateByTrigger", "false");
        field.setExtraAttrs(extraAttr);
        field.setUpdatable(true);
        FieldViewModel fieldViewModel=new FieldViewModel();
        fieldViewModel.setMaxValue(999999999);
        fieldViewModel.setMinValue(-999999999);
        fieldViewModel.setPrecision(2);
        field.setFieldViewModel(fieldViewModel);
        field.setIdFieldFlag(false);
        field.setNameFieldFlag(false);
        field.setMainDetailFieldFlag(false);
        field.setDefaultMemberOfListFlag(true);
        Entity entity = entityManagerService.getMetadataManager().getEntity("Salary_details");
        field.setOwner(entity);
        entityManagerService.createPlainField(entity.getEntityCode(), field);
    }
    /**
     * 将中文字符串转换为拼音
     * @param chinese 中文字符串
     * @return 拼音字符串
     */
    private static String toPinyin(String chinese) {
        StringBuilder pinyin = new StringBuilder();
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);

        char[] chars = chinese.toCharArray();
        for (char c : chars) {
            if (c > 128) {
                try {
                    pinyin.append(PinyinHelper.toHanyuPinyinStringArray(c, format)[0]);
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    e.printStackTrace();
                }
            } else {
                pinyin.append(c);
            }
        }

        return pinyin.toString();
    }

    /**
     * 工资项目管理删除操作
     * @param recordId
     */
    public void removeFieldAndUpdateForm(ID recordId){
        try {
            EntityManagerService entityManagerService = ContextAwareHolder.loadContextAware().getBean(EntityManagerService.class);
            PersistenceManager pm = ContextAwareHolder.loadContextAware().getBean(PersistenceManager.class);
            CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
            EntityRecord entityRecord = crudService.queryById(recordId);
            Integer withholdingType = entityRecord.getFieldValue("withholding_type");//扣缴类型
            String withholdingTypeString = enumMap.get(withholdingType);
            //通过字段 中文名找到对应的英文名
            String projectName = entityRecord.getFieldValue("project_name");
            Entity salaryDetails = pm.getMetadataManager().getEntity("Salary_details");//工资明细
            Optional<Field> first = salaryDetails.getFieldSet().stream()
                    .filter(field -> projectName.equals(field.getLabel())) // 过滤条件
                    .findFirst();// 找到第一个匹配项
            if (!first.isPresent()) return;
            //获取英文名
            Field field = first.get();
            String name = field.getName();
            entityManagerService.deleteField("Salary_details", name);
            //修改表单配置
            removeFormConfig(withholdingTypeString, projectName,name);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 修改表单配置
     *
     * @param withholdingTypeString
     * @param projectName
     * @param name //字段英文名称
     */
    public void removeFormConfig(String withholdingTypeString, String projectName, String name){
        //修改表单
        EntityRecord formLayoutEntityRecord = crudService.queryRecordById(ID.valueOf("0000008-55a978bd5c6549d280cce9b6798b38e3"));
        String layoutjson = formLayoutEntityRecord.getFieldValue("layoutJson");
        JSONObject jsonObject = JSON.parseObject(layoutjson);
        //最大部件
        JSONArray widgetList = jsonObject.getJSONArray("widgetList");

        for (int i = 0; i < widgetList.size(); i++) {
            JSONObject widget = widgetList.getJSONObject(i);
            JSONArray tabs = widget.getJSONArray("tabs");
            if (!CollectionUtils.isEmpty(tabs)){
                JSONObject jsonObject1 = tabs.getJSONObject(0).getJSONObject("options");
                if (jsonObject1!=null){
                    String label =String.valueOf( jsonObject1.get("label"));
                    //找到对应项
                    if (label.equals(withholdingTypeString)){
                        Integer widgetList1Index=null;
                        //获取对应部件
                        JSONArray widgetList1 = tabs.getJSONObject(0).getJSONArray("widgetList");
                        over:
                        for (int j = 0; j <widgetList1.size() ; j++) {
                            JSONObject jsonObject2 = widgetList1.getJSONObject(j);
                            JSONArray cols = jsonObject2.getJSONArray("cols");
                            for (int k = 0; k <cols.size() ; k++) {
                                JSONObject jsonObject3 = cols.getJSONObject(k);
                                JSONArray widgetList2 = jsonObject3.getJSONArray("widgetList");
                                if (!CollectionUtils.isEmpty(widgetList2)){
                                    String fieldLabel = String.valueOf(widgetList2.getJSONObject(0).getJSONObject("options").get("label"));
                                    fieldLabel=fieldLabel.replaceAll("[+-]", "");
                                    if (fieldLabel.equals(projectName)){//找到删除的组件
                                        if (cols.size()==1){//证明第一个
                                            //删除整个widgetList
                                            widgetList1.remove(j);
                                        }else{
                                            cols.remove(k);
                                            // 获取出索引位置
                                            if (j!=widgetList1.size()-1){
                                                widgetList1Index=j;
                                            }
                                        }
                                        break over;//直接结束
                                    }
                                }

                            }
                        }
                        if (widgetList1Index!=null){
                            int insertIndex;
                            if ("应发工资".equals(label)){
                                insertIndex=widgetList1.size() - 2;
                            }else{
                                insertIndex=widgetList1.size() - 1;
                            }
                            //调整表单布局位置
                            //获取最后一行
                            JSONObject jsonObject2 = widgetList1.getJSONObject(insertIndex);
                            JSONArray cols = jsonObject2.getJSONArray("cols");
                            JSONObject jsonObject4;
                            if (cols.size()==1){
                                //删除
                                jsonObject4 = cols.getJSONObject(0);
                                widgetList1.remove(insertIndex);
                            }else{
                                jsonObject4 = cols.getJSONObject(cols.size() - 1);
                                cols.remove(cols.size()-1);
                            }
                            JSONObject jsonObject3 = widgetList1.getJSONObject(widgetList1Index);
                            JSONArray cols1 = jsonObject3.getJSONArray("cols");
                            cols1.add(jsonObject4);
                        }
                        break;
                    }
                }

            }
        }
        //修改对应的事件
        JSONObject formConfig = jsonObject.getJSONObject("formConfig");

        String onFormDataChange = formConfig.getString("onFormDataChange");

        String cleanedScript = onFormDataChange.replaceAll("[+\\-*/]\\s*\\b"+name+"\\b", "");

        cleanedScript = cleanedScript.replaceAll("(?m)^[\\s\\u3000]*var\\s+"+name+"\\s*=\\s*[^;]+;[\\s\\u3000]*\r?\n?", "");

        formConfig.put("onFormDataChange", cleanedScript);
        // 更新 layoutJson
        String jsonString = JSON.toJSONString(jsonObject);
        formLayoutEntityRecord.setFieldValue("layoutJson", jsonString);
        crudService.updateRecord(formLayoutEntityRecord);

    }
}
