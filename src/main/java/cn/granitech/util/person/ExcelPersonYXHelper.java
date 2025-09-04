package cn.granitech.util.person;


import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.LayoutService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.util.person.entity.ReferenceDataQuery;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.impl.EntityRecordImpl;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.variantorm.util.MDHelper;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.redisson.misc.Hash;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: Xing ShenDa
 * @date: 2025/04/28
 * @version: 1.0.1
 * @description: Excel个人助手
 */
public class ExcelPersonYXHelper {
    private final static Logger log = LoggerFactory.getLogger(ExcelPersonYXHelper.class);
    static SimpleDateFormat simpleDateFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private static final List<String> DATA_SOURCE_TYPE = Arrays.asList("Option","Tag","Boolean","Reference");

    // 实体信息常量
    /** @description:  实体英文名称 */
    public static final String ENTITY_NAME = "name";
    /** @description:  实体中文名称 */
    public static final String ENTITY_LABEL = "label";
    /** @description:  实体编码(唯一) */
    public static final String ENTITY_CODE = "entityCode";
    /** @description:  实体物理名称 */
    public static final String PHYSICAL_NAME = "physicalName";

    // 字段信息常量
    /** @description:  实体字段集合 */
    public static final String FIELD_LIST = "fieldList";
    /** @description:  字段英文名称 */
    public static final String FIELD_NAME = "name";
    /** @description:  字段中文名称 */
    public static final String FIELD_LABEL = "label";
    /** @description:  字段类型 */
    public static final String FIELD_type = "type";
    /** @description:  保留字段(true:系统字段,false:个人创建) */
    public static final String FIELD_RESERVED = "reserved";
    /** @description:  引用实体字段referTo */
    public static final String FIELD_REFER_TO = "referTo";
    /** @description:  字段选择数据 */
    public static final String FIELD_DATA = "data";
    /*是否允许为空值 true为可以 false必填*/
    public static final String REQUIRED="required";


    /**
     * 持久层管理器，可以从中获取元数据信息和数据存取接口
     */
    private static final PersistenceManager pm = SpringHelper.getBean(PersistenceManager.class);

    private static final CrudService crud = SpringHelper.getBean(CrudService.class);

    private static final LayoutService layoutService = SpringHelper.getBean(LayoutService.class);
    /*
     * 以下为系统支持的字段类型
     * PrimaryKey: 主键
     * Boolean: 布尔
     * Integer: 整数
     * Decimal: 精度小数
     * Money: 金额
     * Text: 文本
     * TextArea: 长文本
     * Option: 单选项
     * Tag: 标签
     * AreaSelect: 区域选择
     * Date: 日期
     * DateTime: 日期时间
     * Picture: 图片
     * File: 文件
     * Location: 定位
     * Reference: 一对一引用
     * ReferenceList: 多对多引用
     * Status: 状态
     */
    /**
     *  Excel可使用的字段类型集合
     */
    private static final List<String> EXCEL_FIELD_TYPE_LIST = Arrays.asList("Boolean","Integer", "Decimal", "Money", "Text", "TextArea", "Option", "Date", "DateTime", "Reference",
            "AreaSelect");
    /**
     * 定义Excel需要必加并且需要隐藏的字段类型集合
     */
    private static final List<String> EXCEL_HIDE_FIELD_TYPE_LIST = Arrays.asList("PrimaryKey");
    /**
     * 定义Excel需要获取下拉框数据的字段类型集合
     */
    private static final List<String> EXCEL_DATA_FIELD_TYPE_LIST = Arrays.asList("Option","Tag","Boolean");
    /**
     * 定义Excel需要获取下拉框数据的特殊字段类型集合
     */
    private static final List<String> EXCEL_SPECIAL_FIELD_TYPE_LIST = Arrays.asList("Reference");
    /**
     * 定义系统字段
     */
    public static final List<String> SYSTEM_FIELDS= Arrays.asList("createdOn","createdBy","modifiedOn","modifiedBy",
            "ownerUser","ownerDepartment","approvalConfigId","approvalStatus","lastApprovedBy","lastApprovedOn","lastApprovalRemark");

    public static Map<String, Object> getExcelEntityFieldType(
            String entityName,
            List<String> fields,
            List<ReferenceDataQuery> referenceDataQuery) {

        Map<String, Object> resultMap = new HashMap<>();
        Entity entity = EntityHelper.getEntity(entityName);
        resultMap.put(ENTITY_NAME, entity.getName());
        resultMap.put(ENTITY_LABEL, entity.getLabel());
        resultMap.put(ENTITY_CODE, entity.getEntityCode());
        resultMap.put(PHYSICAL_NAME, entity.getPhysicalName());
        List<Map<String, Object>> resultList = new ArrayList<>();

        // 1. 先收集实体所有字段（与原逻辑一致）
        entity.getFieldSet().forEach(field -> {
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put(FIELD_NAME, field.getName());
            fieldMap.put(FIELD_LABEL, field.getLabel());  // 先使用默认标签
            fieldMap.put(FIELD_type, field.getType().getName());
            fieldMap.put(FIELD_RESERVED, MDHelper.isReservedField(field));
            fieldMap.put(FIELD_REFER_TO, null);
            fieldMap.put(REQUIRED, field.isNullable());

            if (field.getReferTo() != null) {
                Entity fieldEntity = field.getReferTo().iterator().next();
                fieldMap.put("referTo", fieldEntity.getName());
            }

            if (EXCEL_DATA_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                if (field.getType().getName().equals("Option")) {
                    fieldMap.put(FIELD_DATA, getOptionData(entityName, field.getName()));
                } else if (field.getType().getName().equals("Boolean")) {
                    fieldMap.put(FIELD_DATA, getBooleanData());
                } else if (field.getType().getName().equals("Tag")) {
                    fieldMap.put(FIELD_DATA, getTagsData(entityName, field.getName()));
                }
            } else if (EXCEL_SPECIAL_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                fieldMap.put(FIELD_DATA, getReferenceData(entityName, field.getName(), referenceDataQuery));
            }

            resultList.add(fieldMap);
        });

        List<Map<String, Object>> filterList = new ArrayList<>();
        // 2. 筛选字段：按前端fields顺序遍历，同时处理自定义标签
        if (ObjectUtil.isNotEmpty(fields)) {
            // 遍历前端传入的fields（保证顺序）
            for (int i = 0; i < fields.size(); i++) {  // 使用索引遍历，方便匹配customLabels
                String fieldName = fields.get(i);

                // 从实体字段列表中匹配对应字段
                for (Map<String, Object> field : resultList) {
                    String currentFieldName = String.valueOf(field.get(FIELD_NAME));

                    // 匹配字段名，且符合字段类型要求
                    if (currentFieldName.equals(fieldName)
                            && (EXCEL_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type)))
                            || EXCEL_HIDE_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type))))) {


                        filterList.add(field);
                        break;  // 找到后退出内层循环，避免重复添加
                    }
                }
            }
            resultMap.put(FIELD_LIST, filterList);
        } else {
            // 原逻辑：无fields时的处理（保持不变）
            resultList.forEach(field -> {
                String fieldType = String.valueOf(field.get(FIELD_type));
                String fieldName = String.valueOf(field.get(FIELD_NAME));
                boolean isWantedType = EXCEL_FIELD_TYPE_LIST.contains(fieldType);

                if (isWantedType  && !EXCEL_HIDE_FIELD_TYPE_LIST.contains(fieldType)) {
                    filterList.add(field);
                }
            });
            resultMap.put(FIELD_LIST, filterList);
        }

        return resultMap;
    }

    /**
     * 车辆管理下载模板
     * @param entityName
     * @param fields
     * @param referenceDataQuery
     * @param customLabels
     * @return
     */
    public static Map<String, Object> getExcelEntityFieldTypes(
            String entityName,
            List<String> fields,
            List<ReferenceDataQuery> referenceDataQuery,
            List<String> customLabels) {  // 新增customLabels参数

        Map<String, Object> resultMap = new HashMap<>();
        Entity entity = EntityHelper.getEntity(entityName);
        resultMap.put(ENTITY_NAME, entity.getName());
        resultMap.put(ENTITY_LABEL, entity.getLabel());
        resultMap.put(ENTITY_CODE, entity.getEntityCode());
        resultMap.put(PHYSICAL_NAME, entity.getPhysicalName());
        List<Map<String, Object>> resultList = new ArrayList<>();

        // 1. 先收集实体所有字段（与原逻辑一致）
        entity.getFieldSet().forEach(field -> {
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put(FIELD_NAME, field.getName());
            fieldMap.put(FIELD_LABEL, field.getLabel());  // 先使用默认标签
            fieldMap.put(FIELD_type, field.getType().getName());
            fieldMap.put(FIELD_RESERVED, MDHelper.isReservedField(field));
            fieldMap.put(FIELD_REFER_TO, null);
            fieldMap.put(REQUIRED, field.isNullable());

            if (field.getReferTo() != null) {
                Entity fieldEntity = field.getReferTo().iterator().next();
                fieldMap.put("referTo", fieldEntity.getName());
            }

            if (EXCEL_DATA_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                if (field.getType().getName().equals("Option")) {
                    fieldMap.put(FIELD_DATA, getOptionData(entityName, field.getName()));
                } else if (field.getType().getName().equals("Boolean")) {
                    fieldMap.put(FIELD_DATA, getBooleanData());
                } else if (field.getType().getName().equals("Tag")) {
                    fieldMap.put(FIELD_DATA, getTagsData(entityName, field.getName()));
                }
            } else if (EXCEL_SPECIAL_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                fieldMap.put(FIELD_DATA, getReferenceData(entityName, field.getName(), referenceDataQuery));
            }

            resultList.add(fieldMap);
        });

        List<Map<String, Object>> filterList = new ArrayList<>();
        // 2. 筛选字段：按前端fields顺序遍历，同时处理自定义标签
        if (ObjectUtil.isNotEmpty(fields)) {
            // 遍历前端传入的fields（保证顺序）
            for (int i = 0; i < fields.size(); i++) {  // 使用索引遍历，方便匹配customLabels
                String fieldName = fields.get(i);

                // 从实体字段列表中匹配对应字段
                for (Map<String, Object> field : resultList) {
                    String currentFieldName = String.valueOf(field.get(FIELD_NAME));

                    // 匹配字段名，且符合字段类型要求
                    if (currentFieldName.equals(fieldName)
                            && (EXCEL_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type)))
                            || EXCEL_HIDE_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type))))) {

                        // 3. 处理自定义标签：如果存在且不为空，则覆盖默认标签
                        if (customLabels != null && i < customLabels.size()) {
                            String customLabel = customLabels.get(i);
                            if (StringUtils.hasText(customLabel)) {  // 确保自定义标签有效
                                field.put(FIELD_LABEL, customLabel);
                            }
                        }

                        filterList.add(field);
                        break;  // 找到后退出内层循环，避免重复添加
                    }
                }
            }
            resultMap.put(FIELD_LIST, filterList);
        } else {
            // 原逻辑：无fields时的处理（保持不变）
            resultList.forEach(field -> {
                String fieldType = String.valueOf(field.get(FIELD_type));
                String fieldName = String.valueOf(field.get(FIELD_NAME));
                boolean isWantedType = EXCEL_FIELD_TYPE_LIST.contains(fieldType);

                if (isWantedType  && !EXCEL_HIDE_FIELD_TYPE_LIST.contains(fieldType)) {
                    filterList.add(field);
                }
            });
            resultMap.put(FIELD_LIST, filterList);
        }

        return resultMap;
    }
    /**
     * @author: Xing ShenDa
     * @date: 2025/04/30
     * @version: 1.0.1
     * @description: 获取Excel使用的实体类字段类型
     * @Param: entityName 实体类名称
     * @Param: fields 需要填写的字段列表
     * @return Map<String, Object>
     *//*
    public static Map<String, Object> getExcelEntityFieldType(String entityName, List<String> fields,List<ReferenceDataQuery> referenceDataQuery) {
        Map<String, Object> resultMap = new HashMap<>();
        Entity entity = EntityHelper.getEntity(entityName);
        resultMap.put(ENTITY_NAME, entity.getName());
        resultMap.put(ENTITY_LABEL, entity.getLabel());
        resultMap.put(ENTITY_CODE, entity.getEntityCode());
        resultMap.put(PHYSICAL_NAME, entity.getPhysicalName());
        List<Map<String, Object>> resultList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            Map<String, Object> fieldMap = new HashMap<>();
            fieldMap.put(FIELD_NAME, field.getName());
            fieldMap.put(FIELD_LABEL, field.getLabel());
            fieldMap.put(FIELD_type, field.getType().getName());
            fieldMap.put(FIELD_RESERVED, MDHelper.isReservedField(field));
            fieldMap.put(FIELD_REFER_TO, null);
            fieldMap.put(REQUIRED, field.isNullable());
            if (field.getReferTo() != null) {
                Entity fieldEntity = field.getReferTo().iterator().next();
                fieldMap.put("referTo", fieldEntity.getName());
            }
            if (EXCEL_DATA_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                if (field.getType().getName().equals("Option")) {
                    fieldMap.put(FIELD_DATA, getOptionData(entityName, field.getName()));
                } else if (field.getType().getName().equals("Boolean")) {
                    fieldMap.put(FIELD_DATA, getBooleanData());
                } else if (field.getType().getName().equals("Tag")) {
                    fieldMap.put(FIELD_DATA, getTagsData(entityName, field.getName()));
                }
            } else if (EXCEL_SPECIAL_FIELD_TYPE_LIST.contains(field.getType().getName())) {
                fieldMap.put(FIELD_DATA, getReferenceData(entityName, field.getName(),referenceDataQuery));
            }
            resultList.add(fieldMap);
        });
        List<Map<String, Object>> filterList = new ArrayList<>();
        // 筛选需要的字段
        if (ObjectUtil.isNotEmpty(fields)) {
            resultList.forEach(field -> {
                // 筛选需要的字段并且符合当前可实现的字段类型 + 需要隐藏字段
                if ((fields.contains(String.valueOf(field.get(FIELD_NAME))) && EXCEL_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type)))) ||
                        EXCEL_HIDE_FIELD_TYPE_LIST.contains(String.valueOf(field.get(FIELD_type)))) {
                    filterList.add(field);
                }
            });
            resultMap.put(FIELD_LIST, filterList);
        } else {
            resultList.forEach(field -> {
                // 获取字段类型和名称
                String fieldType = String.valueOf(field.get(FIELD_type));
                String fieldName = String.valueOf(field.get(FIELD_NAME));

                // 判断是否是需要的字段类型或者是隐藏字段类型
                boolean isWantedType = EXCEL_FIELD_TYPE_LIST.contains(fieldType);

                // 判断是否是系统字段
                boolean isSystemField = SYSTEM_FIELDS.contains(fieldName);

                // 如果是需要的字段类型并且不是系统字段，则添加到filterList
                if (isWantedType && !isSystemField &&  !EXCEL_HIDE_FIELD_TYPE_LIST.contains(fieldType)) {
                    filterList.add(field);
                }
            });
            resultMap.put(FIELD_LIST, filterList);
        }
        return resultMap;
    }
*/

    /**
     *
     * @author: Xing ShenDa
     * @date: 2025/05/04
     * @version: 1.0.1
     * @description: 获取Option类型的下拉框数据
     * @Param: entityName 实体类名称
     * @Param: fieldName 字段名称
     * @return List<Map<String,String>>
     */
    public static List<Map<String, String>> getOptionData(String entityName, String fieldName) {
        List<Map<String, String>> resultList = new ArrayList<>();
        List<OptionModel> optionModelList = pm.getOptionCacheManager().getOptions(entityName, fieldName);
        optionModelList.forEach(om -> {
            Map<String, String> optionMap = new HashMap<>();
            optionMap.put("label", String.valueOf(om.getLabel()));
            optionMap.put("value", String.valueOf(om.getValue()));
            resultList.add(optionMap);
        });
        return resultList;
    }

    /**
     *
     * @author: Xing ShenDa
     * @date: 2025/05/04
     * @version: 1.0.1
     * @description: 获取Tags类型的下拉框数据
     * @Param: entityName 实体类名称
     * @Param: fieldName 字段名称
     * @return List<Map<String,String>>
     */
    public static List<Map<String, String>> getTagsData(String entityName, String fieldName) {
        List<Map<String, String>> resultList = new ArrayList<>();
        List<TagModel> tagModelList = pm.getTagCacheManager().getTags(entityName, fieldName);
        tagModelList.forEach(om -> {
            Map<String, String> optionMap = new HashMap<>();
            optionMap.put("label", String.valueOf(om.getValue()));
            optionMap.put("value", String.valueOf(om.getValue()));
            resultList.add(optionMap);
        });
        return resultList;
    }

    /**
     *
     * @author: Xing ShenDa
     * @date: 2025/05/04
     * @version: 1.0.1
     * @description: 获取Boolean类型的下拉框数据
     * @return List<Map<String,String>>
     */
    public static List<Map<String, String>> getBooleanData() {
        List<Map<String, String>> resultList = new ArrayList<>();
        Map<String, String> optionMap = new HashMap<>();
        optionMap.put("label", "是");
        optionMap.put("value", "1");
        resultList.add(optionMap);
        Map<String, String> optionMap2 = new HashMap<>();
        optionMap2.put("label", "否");
        optionMap2.put("value", "0");
        resultList.add(optionMap2);
        return resultList;
    }


    /**
     *
     * @author: Xing ShenDa
     * @date: 2025/05/04
     * @version: 1.0.1
     * @description: 获取一对一引用类型的下拉框数据(开发中...)
     * @Param: entityName 实体类名称
     * @Param: fieldName 字段名称
     * @return List<Map<String,String>>
     */
    public static List<Map<String, String>> getReferenceData(String entityName, String fieldName, List<ReferenceDataQuery> referenceDataQuery) {
        List<Map<String, String>> resultList = new ArrayList<>();

        Entity entity = pm.getMetadataManager().getEntity(entityName);

        Field field = entity.getField(fieldName);

        Set<Entity> referTo = field.getReferTo();
        if (CollectionUtils.isEmpty(referTo)) {
            return resultList;
        }

        Entity oneEntity = referTo.iterator().next();

        Field referencedEntityField = oneEntity.getNameField();
        String nameField = referencedEntityField != null ? referencedEntityField.getName() : null;

        Field idField = oneEntity.getIdField();
        String idFieldName = idField.getName();

        // 构造查询字段
        String[] fieldNames;
        if (nameField == null) {
            fieldNames = new String[]{idFieldName};
        } else {
            fieldNames = new String[]{idFieldName, nameField};
        }
        String sql=null;
        if (!CollectionUtils.isEmpty(referenceDataQuery)){
            Optional<ReferenceDataQuery> first = referenceDataQuery.stream().
                    filter(item -> oneEntity.getName().equals(item.getEntityName())).findFirst();
            if (first.isPresent()){
                ReferenceDataQuery filterReferenceDataQuery = first.get();
                sql=filterReferenceDataQuery.getSql();
            }
        }

        List<EntityRecord> entityRecords = crud.queryListRecord(
                oneEntity.getName(), sql, null, null, null, fieldNames);

        resultList = entityRecords.stream()
                .map(record -> {
                    Map<String, String> map = new HashMap<>();
                    ID fieldValue = record.getFieldValue(idFieldName);
                    String id = fieldValue != null ? fieldValue.getId() : null;

                    String label = nameField == null || record.getFieldValue(nameField) == null
                            ? id
                            : record.getFieldValue(nameField).toString();

                    map.put("label", label);
                    map.put("value", id);
                    return map;
                })
                .collect(Collectors.toList());

        return resultList;
    }








    /* 以下为Excel通用方法 */

    /**
     * 设置下拉框内容 - 下载模板功能可通用方法
     * @param workbook 需要设置的工作簿
     * @param sheet 需要设置下拉框的sheet页
     * @param sheetHidden 是否隐藏sheet页 默认false/不隐藏  true/隐藏
     * @param sheetIx 第几个sheet 默认从0开始表示第一个sheet页 用于判断隐藏sheet页是第几个sheet
     * @param dropDownName 需要下拉框的标题头名称 如: `角色`需要下拉框 则传入值为 "角色" 默认生成sheet页名称为 "角色下拉数据源"
     * @param pullDownValue 下拉框的值 格式[{label:下拉框显示值  value:后台存储值}]
     * @param firstRow 下拉框从哪一行开始
     * @param lastRow 下拉框到哪一行结束
     * @param firstCol 下拉框从哪一列开始
     * @param lastCol 下拉框到哪一列结束
     */
    public static void createDropDownList(SXSSFWorkbook workbook, SXSSFSheet sheet,
                                          Boolean sheetHidden, int sheetIx, String dropDownName,
                                          List<Map<String,String>> pullDownValue,
                                          int firstRow, int lastRow, int firstCol, int lastCol){
        // 创建sheet
        SXSSFSheet dropDownSheet = workbook.createSheet(dropDownName+"下拉数据源");
        // 是否隐藏sheet
        workbook.setSheetHidden(sheetIx, sheetHidden);
        // 定义从第几行开始
        int rowNO = 0;
        SXSSFRow row = null;
        // 默认第一行为标题 label:表格下拉框显示值  value:后台存储值
        row = dropDownSheet.createRow(rowNO++);
        // 设置背景色
        row.setHeight((short) 400);
        // 默认第一列为 表格下拉框显示值
        row.createCell(0).setCellValue("label");
        // 默认第二列为 后台存储值
        row.createCell(1).setCellValue("value");
        // 设置下拉框的值
        for (Map<String,String> value : pullDownValue) {
            // 创建行
            SXSSFRow rowValue = null;
            // 循环创建行 从第二行开始
            rowValue = dropDownSheet.createRow(rowNO++);
            // 设置背景色
            rowValue.setHeight((short) 400);
            // 显示下拉框的值
            rowValue.createCell(0).setCellValue(String.valueOf(value.get("label")));
            // 后台存储的值
            rowValue.createCell(1).setCellValue(String.valueOf(value.get("value")));
        }
        // 创建名称，可被其他单元格引用
        Name categoryName = workbook.createName();
        // 定义名称
        categoryName.setNameName("hidden"+sheetIx);
        // 设置名称引用的公式
        // 使用像'A1：B1'这样的相对值会导致在Microsoft Excel中使用工作簿时名称所指向的单元格的意外移动，
        // 通常使用绝对引用，例如'$A$1:$B$1'可以避免这种情况。
        // 设置选择值范围为: 引用格式[sheet名称!$A$2:$A$值列表大小+1(如果没有值则为2)]
        categoryName.setRefersToFormula(dropDownName+"下拉数据源!" + "$A$2:$A$" + (pullDownValue.size() == 0 ? 2 : pullDownValue.size() + 1));
        // 设置下拉选择的格式
        DataValidationHelper helper = sheet.getDataValidationHelper();
        // CellRangeAddressList(int firstRow, int lastRow, int firstCol, int lastCol)
        // firstRow : 下拉框从哪一行开始
        // lastRow : 下拉框到哪一行结束
        // firstCol : 下拉框从哪一列开始
        // lastCol : 下拉框到哪一列结束
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, firstCol,lastCol);
        //设置下拉框数据
        DataValidationConstraint constraint = helper.createFormulaListConstraint("hidden"+sheetIx);
        DataValidation dataValidation = helper.createValidation(constraint, addressList);
        //Excel兼容性问题
        if (dataValidation instanceof XSSFDataValidation){
            dataValidation.setSuppressDropDownArrow(true);
            // 是否开启错误提示(数据校验) false/不开启 true/开启
            dataValidation.setShowErrorBox(false);
        } else {
            dataValidation.setSuppressDropDownArrow(false);
        }
        sheet.addValidationData(dataValidation);
    }






    /**
     * 设置标题头内容 - 下载模板功能可通用方法
     * @param rowNo 从第几行开始设置 一般默认从第0行开始(表格第一行)
     * @param sheet 需要设置的工作薄
     * @param titleList 需要设置标题头内容详情 {label:字段中文名  hasEdit: 编辑权限(true/false)  isSys: 是否系统字段(1[是]/0[否])}
     * @param hssfStyle 表头的样式
     */
    public static void setTableHeader(int rowNo, SXSSFSheet sheet, List<Map<String, Object>> titleList, CellStyle hssfStyle){
        SXSSFRow row = null;
        SXSSFCell cell = null;
        row = sheet.createRow(rowNo++);
        // 两个for循环，生成execl的标题
        for (int i = 0; i < titleList.size(); i++) {

            // 获取标题头显示的内容 label:字段中文名  hasEdit: 编辑权限(true/false)  isSys: 是否系统字段(1[是]/0[否])
            Map<String, Object> title = titleList.get(i);
/*            Boolean required = (Boolean)title.get(REQUIRED);//是否允许为空值*/
            String label = String.valueOf(title.get("label"));
           /* if (!required){
                label+="(必填)";
            }*/
            cell = row.createCell(i);
            cell.setCellValue(label);
            cell.setCellStyle(hssfStyle);
            // 判断是否隐藏列
            if(ObjectUtil.isNotEmpty(title.get("hasEdit"))){
                if (!!Boolean.parseBoolean(String.valueOf(title.get("hasEdit")))){
                    sheet.setColumnHidden(i, true);
                }
            }
        }
    }

    /**
     * 将数据传入单元格中
     * @param rowNo 从第几行开始设置 一般默认从第0行开始(表格第一行)
     * @param sheet 需要设置的工作薄
     * @param data 需要传入的数据 格式[{字段名:字段值}]  需要拿取字段名称后再进行循环插入数据至单元格中
     * @param hssfStyle 样式
     */
    public static void addDataToCells(int rowNo, SXSSFSheet sheet, List<Map<String, Object>> data,List<String> title_key,CellStyle hssfStyle){
        SXSSFRow row = null;
        // 两个for循环，生成execl的标题
        for (int i = 0; i < data.size(); i++) {
            SXSSFCell cell = null;
            row = sheet.createRow(rowNo++);
            Map<String, Object> rowData = data.get(i);
            for (int j = 0; j < title_key.size(); j++) {
                String key = title_key.get(j);
                cell = row.createCell(j);
                if (ObjectUtil.isNotEmpty(rowData.get(key))) {
                    cell.setCellValue(String.valueOf(rowData.get(key)));
                }
            }
        }
    }



    public static Object getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    double value = cell.getNumericCellValue();
                    if (value == Math.floor(value) && !Double.isInfinite(value)) {
                        return (long) value;
                    } else {
                        return value;
                    }
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return null;
        }
    }
    // 手动判断是否为日期格式
    public static boolean isCellDateFormatted(Cell cell) {
        if (cell.getCellType() != CellType.NUMERIC) {
            return false;
        }

        double numericValue = cell.getNumericCellValue();
        if (numericValue < 1 || numericValue > 9999999) {
            return false; // Excel 日期通常在 1（1900-01-01）到 9999999 之间
        }
        String formatString = cell.getCellStyle().getDataFormatString();

        return formatString.contains("m/d") || formatString.contains("yyyy-mm-dd")
                || formatString.contains("[$-") || formatString.contains("dd-mm-yyyy");
    }

    // 将单元格值转换为字符串（用于列名）
    public static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    /**
     * 根据给定的 label 查找对应的 value。
     *
     * @param sheet 包含下拉数据源的工作表
     * @param targetLabel 要查找的目标 label
     * @return 找到的 value，如果未找到则返回 null
     */
    public static String getValueByLabel(Sheet sheet, String targetLabel) {
        targetLabel=targetLabel.trim();
        // 获取第一行（标题行）
        Row headerRow = sheet.getRow(0);
        if (headerRow == null || headerRow.getLastCellNum() < 2) {
            return null; // 如果没有足够的列，则返回 null
        }

        // 确定 "label" 和 "value" 列的位置
        int labelColumnIndex = -1;
        int valueColumnIndex = -1;

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell == null) continue;

            String headerText = ExcelPersonYXHelper.getCellValueAsString(cell).trim().toLowerCase();
            if ("label".equals(headerText)) {
                labelColumnIndex = i;
            } else if ("value".equals(headerText)) {
                valueColumnIndex = i;
            }

            if (labelColumnIndex != -1 && valueColumnIndex != -1) {
                break; // 找到两个列后退出循环
            }
        }

        if (labelColumnIndex == -1 || valueColumnIndex == -1) {
            return null; // 如果找不到 "label" 或 "value" 列，则返回 null
        }

        // 遍历数据行查找目标 label
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            Cell labelCell = row.getCell(labelColumnIndex);
            if (labelCell == null) continue;

            String labelValue = ExcelPersonYXHelper.getCellValueAsString(labelCell).trim();
            if (targetLabel.equals(labelValue)) {
                // 找到目标 label，读取对应的 value
                Cell valueCell = row.getCell(valueColumnIndex);
                if (valueCell != null) {
                    return ExcelPersonYXHelper.getCellValueAsString(valueCell).trim();
                }
            }
        }

        return null; // 如果未找到目标 label，则返回 null
    }

    //转换数据类型
    public static Object convertDataTypes(Object value, String typeName, String key, Workbook workbook) {
        try {
            if (DATA_SOURCE_TYPE.contains(typeName)) {
                String dataSource = key + "下拉数据源";
                if (!"主从关联Id".equals(key)) {
                    Sheet sheet = workbook.getSheet(dataSource);
                    if (sheet == null) {
                        throw new RuntimeException("数据源未找到，请重新下载模板！");
                    }
                    Object valueByLabel = ExcelPersonYXHelper.getValueByLabel(sheet, String.valueOf(value));
                    if (!("Reference".equals(typeName) || "Tag".equals(typeName))) {
                        return Integer.parseInt(String.valueOf(valueByLabel));
                    }
                    return valueByLabel;
                }
            } else if ("DateTime".equals(typeName)) {
                if (value instanceof Date) {
                    return /*simpleDateFormat.format(value);*/value;
                } else if (value instanceof Number) {
                    // 处理时间戳 Long 或 Double
                    long timestamp = ((Number) value).longValue();
                    return simpleDateFormat.format(new Date(timestamp));
                } else if (value != null) {
                    String dateStr = String.valueOf(value).trim();
                    if (dateStr.isEmpty()) return null;
                    return simpleDateFormat.parse(dateStr);
                }
            } else if ("Date".equals(typeName)) {
                if (value instanceof Date) {
                    return /*sdf.format(value)*/value ;
                } else if (value instanceof Number) {
                    long timestamp = ((Number) value).longValue();
                    return sdf.format(new Date(timestamp));
                } else if (value != null) {
                    String dateStr = String.valueOf(value).trim();
                    if (dateStr.isEmpty()) return null;
                    return sdf.parse(dateStr);
                }
            } else if ("Text".equals(typeName) || "TextArea".equals(typeName)) {
                return value == null ? "" : String.valueOf(value);
            } else if ("Boolean".equals(typeName)) {
                if (value instanceof Boolean) {
                    return value;
                } else if (value instanceof String) {
                    String str = ((String) value).trim().toLowerCase();
                    if (str.equals("是") || str.equals("yes") || str.equals("1") || str.equals("true")) {
                        return true;
                    } else if (str.equals("否") || str.equals("no") || str.equals("0") || str.equals("false")) {
                        return false;
                    }
                    return null; // 不合法布尔值
                } else if (value instanceof Number) {
                    return ((Number) value).intValue() != 0;
                }
                return null;
            } else if ("Integer".equals(typeName)) {
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                } else if (value != null && !String.valueOf(value).isEmpty()) {
                    return Integer.parseInt(String.valueOf(value));
                }
                return null;
            } else if ("Long".equals(typeName)) {
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                } else if (value != null && !String.valueOf(value).isEmpty()) {
                    return Long.parseLong(String.valueOf(value));
                }
                return null;
            } else if ("Decimal".equals(typeName) || "Money".equals(typeName)) {
                if (value instanceof BigDecimal) {
                    return value;
                } else if (value instanceof Number) {
                    return BigDecimal.valueOf(((Number) value).doubleValue());
                } else if (value != null && !String.valueOf(value).isEmpty()) {
                    return new BigDecimal(String.valueOf(value));
                }
                return BigDecimal.ZERO;
            }

            // 默认返回原始值
            return value;

        } catch (Exception e) {
            System.err.println("【字段转换错误】key: " + key + ", typeName: " + typeName + ", value: " + value);
            e.printStackTrace();
            return null; // 出错时返回 null，避免中断整个流程
        }
    }
    //查询实体中所有字段

    public static List<Map<String, Object>> getEntityFields(String entityName, String modelName) {
        Map<String, Object> layoutList = layoutService.getLayoutList(entityName, modelName);

        // 获取 LIST 对象
        Map<String, Object> listData = (Map<String, Object>) layoutList.get("LIST");

        Object all = listData.get("ALL");
        String configJson=null;
        //判断配置类型转换
        if (all instanceof HashMap){
            Map<String, Object> map = (Map<String, Object>) listData.get("ALL");
            configJson=String.valueOf(map.get("config"));
        }else if(all instanceof EntityRecordImpl){
            // 获取 ALL 配置
            EntityRecordImpl allConfig = (EntityRecordImpl) listData.get("ALL");
            configJson=allConfig.getFieldValue("config");
        }else{
            log.error("配置项转换错误");
        }

        // 解析 JSON 字符串为 JSONArray
        JSONArray jsonArray = JSONUtil.parseArray(configJson);

        // 转换为 List<Map<String, Object>>
        List<Map<String, Object>> configList = new ArrayList<>();
        for (Object item : jsonArray) {
            if (item instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;
                configList.add(map);
            }
        }

        return configList;
    }
    //匹配对应的类型 返回相应的值
    public static String processValue(Object value,Field field1, Map<String, List<Map<String,String>>> dropDownMap) {
        if (value == null) {
            return "";
        }
        if (value instanceof IDName) {
            return ((IDName) value).getName();
        }else if(value instanceof ID){
            if (field1!=null && dropDownMap!=null){
                String id = ((ID) value).getId();
                String label = field1.getLabel();
                List<Map<String, String>> maps = dropDownMap.get(label);
                if (!CollectionUtils.isEmpty(maps)){
                    Optional<Map<String, String>> value1 = maps.stream().filter(item -> item.get("value").equals(id)).findFirst();
                    if (value1.isPresent()){
                        Map<String, String> stringStringMap = value1.get();
                        return stringStringMap.get("label");
                    }
                }
            }else{
                System.out.println(value+"有问题");
            }

        } else if (value instanceof OptionModel) {
            return ((OptionModel) value).getLabel();
        } else if (value instanceof List) {
            List<?> list = (List<?>) value;
            if (!CollectionUtils.isEmpty(list) && list.get(0) instanceof UploadItem){
                return "(暂不支持)";
            }else{
                // 提取所有 name 并用逗号分隔
                String result = list.stream()
                        .map(item -> {
                            if (item instanceof IDName) {
                                return ((IDName) item).getName();
                            }else{
                                return item.toString();
                            }})
                        .filter(s -> s != null && !s.isEmpty())
                        .collect(Collectors.joining(","));
                return result;
            }

        } else if (value instanceof Boolean) {
            return (Boolean) value ? "是" : "否";
        } else if (value instanceof Date){
            return simpleDateFormat.format((Date)value);
        }
        return value.toString();
    }

}
