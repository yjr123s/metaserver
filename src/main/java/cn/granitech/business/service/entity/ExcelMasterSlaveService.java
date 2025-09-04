package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.person.ExcelPersonYXHelper;
import cn.granitech.util.person.entity.GenerateTemplate;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.hutool.core.util.ObjectUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class ExcelMasterSlaveService extends BaseService {
    @Autowired
    private CrudService crudService;

    private final Logger log = LoggerFactory.getLogger(getClass());

    SimpleDateFormat simpleDateFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    /**
     * 下载主从结构excel模版
     * @param generateTemplates 模板信息
     * @param request 请求对象
     * @param response 响应对象
     */
    public void downloadMasterSlaveExcelTemplate(List<GenerateTemplate> generateTemplates, HttpServletRequest request, HttpServletResponse response) throws IOException {
        generateTemplates = generateTemplates.stream()
                .sorted(Comparator.comparingInt(GenerateTemplate::getOrder))
                .collect(Collectors.toList());

        SXSSFWorkbook workbook = new SXSSFWorkbook();
        Entity entity = null;
        for (GenerateTemplate generateTemplate : generateTemplates) {
            String englishEntityName = generateTemplate.getEnglishEntityName();
            List<String> fields = generateTemplate.getFields();
            Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(englishEntityName, fields,null);
            Boolean whetherMainTable1 = generateTemplate.getWhetherMainTable();
            String whetherMainTable;
            if (whetherMainTable1){
                whetherMainTable="主表";
                entity= pm.getMetadataManager().getEntity(englishEntityName);
            }else{
                whetherMainTable="从表";
            }
            String name = String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL));
            String sheetName = name + "(" + whetherMainTable + ")";

            // 创建工作表并设置列宽
            SXSSFSheet importDataSheet = workbook.createSheet(sheetName);

            // 列宽
            importDataSheet.setDefaultColumnWidth(20);
            // 以下为样式
            CellStyle hssfStyle = workbook.createCellStyle();
            hssfStyle.setFillForegroundColor((short) 70);
            hssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            DataFormat format = workbook.createDataFormat();
            // 设置单元格格式为常规
            hssfStyle.setDataFormat(format.getFormat("@"));
            // 设置头格式(第一行|)
            CellStyle columnHeadStyle = workbook.createCellStyle();
            // 居中
            columnHeadStyle.setAlignment(HorizontalAlignment.CENTER);

            int rowNo = 0;
            SXSSFRow rowKey = importDataSheet.createRow(rowNo++);
            rowKey.setHeight((short) 400);
            rowKey.setHidden(true);
            SXSSFCell cellName = rowKey.createCell(0);
            cellName.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_NAME)));

            SXSSFCell isMainTable = rowKey.createCell(1);
            isMainTable.setCellValue(whetherMainTable);
            SXSSFCell cellCode = rowKey.createCell(2);
            cellCode.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_CODE)));

            List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
            List<Map<String, Object>> title = new ArrayList<>();
            Map<String, List<Map<String, String>>> dropDownMap = new HashMap<>();
            fieldList = fieldList.stream().filter(item -> !"PrimaryKey".equals(item.get("type")))
                    .collect(Collectors.toList());
            for (Map<String, Object> fieldMap : fieldList) {
                Map<String, Object> titleMap = new HashMap<>();
                titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
                titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));

                if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                    dropDownMap.put(String.valueOf(fieldMap.get("label")), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
                }
                title.add(titleMap);
            }

            if (!dropDownMap.isEmpty()) {
                List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
                for (String dropDownName : dropDownNameList) {
                    List<Map<String, String>> valueList = dropDownMap.get(dropDownName);
                    int index = -1;
                    for (int j = 0; j < title.size(); j++) {
                        Map<String, Object> map = title.get(j);
                        if (String.valueOf(map.get("label")).equals(dropDownName)) {
                            index = j;
                            break;
                        }
                    }
                    if (index != -1) {
                        createDropDownList(workbook, importDataSheet, true, dropDownName, valueList, 2, 10000, index, index);
                    }
                }
            }
            //如果是从表 增加额外列 用来关联主表
            if (!whetherMainTable1){
                Map<String,Object> map=new HashMap<>();
                map.put("label","关联主表行");
                map.put("hasEdit",false);
                title.add(map);

            }
            ExcelPersonYXHelper.setTableHeader(rowNo, importDataSheet, title, hssfStyle);
        }

        String fileName ="导入模板";
        // 生成文件名
        if (entity!=null){
            fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        }
        String fullFileName = fileName + ".xlsx";

        // 设置响应类型
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

        String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
        String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
        response.setHeader("Content-Disposition", contentDisposition);

        response.setHeader("Content-Filename", fullFileName);
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 创建下拉列表及隐藏sheet
     */
    public static void createDropDownList(SXSSFWorkbook workbook, SXSSFSheet sheet,
                                          Boolean sheetHidden, String dropDownName,
                                          List<Map<String, String>> pullDownValue,
                                          int firstRow, int lastRow, int firstCol, int lastCol) {
        // 创建下拉数据源 Sheet
        SXSSFSheet dropDownSheet = workbook.createSheet(dropDownName + "下拉数据源");

        // 获取该 sheet 的实际索引
        int sheetIndex = workbook.getSheetIndex(dropDownSheet);
        workbook.setSheetHidden(sheetIndex, sheetHidden);

        int rowNO = 0;
        SXSSFRow headerRow = dropDownSheet.createRow(rowNO++);
        headerRow.createCell(0).setCellValue("label");
        headerRow.createCell(1).setCellValue("value");

        for (Map<String, String> value : pullDownValue) {
            SXSSFRow dataRow = dropDownSheet.createRow(rowNO++);
            dataRow.createCell(0).setCellValue(value.get("label"));
            dataRow.createCell(1).setCellValue(value.get("value"));
        }

        // 使用唯一命名避免冲突
        String uniqueName = "hidden_" + UUID.randomUUID().toString().replace("-", "");

        Name categoryName = workbook.createName();
        categoryName.setNameName(uniqueName);

        String formula = dropDownSheet.getSheetName() + "!$A$2:$A$" + (pullDownValue.isEmpty() ? 2 : pullDownValue.size() + 1);
        categoryName.setRefersToFormula(formula);

        DataValidationHelper helper = sheet.getDataValidationHelper();
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, firstCol, lastCol);
        DataValidationConstraint constraint = helper.createFormulaListConstraint(uniqueName);
        DataValidation validation = helper.createValidation(constraint, addressList);

        if (validation instanceof XSSFDataValidation) {
            ((XSSFDataValidation) validation).setSuppressDropDownArrow(true);
            ((XSSFDataValidation) validation).setShowErrorBox(true);
        } else {
            validation.setSuppressDropDownArrow(false);
        }

        sheet.addValidationData(validation);
    }

    /**
     * 下载主从结构excel模版 创建单个工作表
     * @param generateTemplates
     * @param request
     * @param response
     * @throws IOException
     */
    public void downloadMasterSlaveExcelTemplates(List<GenerateTemplate> generateTemplates, HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 按顺序排序
        generateTemplates = generateTemplates.stream()
                .sorted(Comparator.comparingInt(GenerateTemplate::getOrder))
                .collect(Collectors.toList());

        SXSSFWorkbook workbook = new SXSSFWorkbook();
        Entity mainEntity = null;

        // 只创建一个工作表
        SXSSFSheet importDataSheet = workbook.createSheet("数据导入模板");
        importDataSheet.setDefaultColumnWidth(20);

        // 样式设置
        CellStyle hssfStyle = workbook.createCellStyle();
        hssfStyle.setFillForegroundColor((short) 70);
        hssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        DataFormat format = workbook.createDataFormat();
        hssfStyle.setDataFormat(format.getFormat("@"));

        CellStyle columnHeadStyle = workbook.createCellStyle();
        columnHeadStyle.setAlignment(HorizontalAlignment.CENTER);

        int rowNo = 0;
        // 隐藏的关键信息行
        SXSSFRow rowKey = importDataSheet.createRow(rowNo++);
        rowKey.setHeight((short) 400);
        rowKey.setHidden(true);

        // 收集所有字段
        List<Map<String, Object>> allFields = new ArrayList<>();
        // 收集所有下拉列表信息
        Map<String, List<Map<String, String>>> dropDownMap = new HashMap<>();

        for (GenerateTemplate generateTemplate : generateTemplates) {
            String englishEntityName = generateTemplate.getEnglishEntityName();
            List<String> fields = generateTemplate.getFields();
            Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(englishEntityName, fields, null);

            // 标记主表实体
            if (generateTemplate.getWhetherMainTable() && mainEntity == null) {
                mainEntity = pm.getMetadataManager().getEntity(englishEntityName);
                // 设置主表信息到隐藏行
                SXSSFCell cellName = rowKey.createCell(0);
                cellName.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL)));
                SXSSFCell isMainTable = rowKey.createCell(1);
                isMainTable.setCellValue("主表");
                SXSSFCell cellCode = rowKey.createCell(2);
                cellCode.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_CODE)));
            }

            String entityLabel = String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL));
            List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);

            // 过滤主键字段并添加实体标识
            fieldList = fieldList.stream()
                    .filter(item -> !"PrimaryKey".equals(item.get("type")))
                    .collect(Collectors.toList());

            // 收集下拉列表信息
            for (Map<String, Object> fieldMap : fieldList) {
                if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                    dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)),
                            (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
                }
            }

            allFields.addAll(fieldList);
        }

        // 处理下拉列表
        if (!dropDownMap.isEmpty()) {
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            for (String dropDownName : dropDownNameList) {
                List<Map<String, String>> valueList = dropDownMap.get(dropDownName);
                int index = -1;
                for (int j = 0; j < allFields.size(); j++) {
                    Map<String, Object> map = allFields.get(j);
                    if (String.valueOf(map.get(ExcelPersonYXHelper.FIELD_LABEL)).equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                if (index != -1) {
                    createDropDownList(workbook, importDataSheet, true, dropDownName, valueList, 2, 10000, index, index);
                }
            }
        }

        // 准备表头数据
        List<Map<String, Object>> title = new ArrayList<>();
        for (Map<String, Object> fieldMap : allFields) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            title.add(titleMap);
        }

        // 设置表头
        ExcelPersonYXHelper.setTableHeader(rowNo, importDataSheet, title, hssfStyle);

        // 生成文件名
        String fileName = "导入模板";
        if (mainEntity != null) {
            fileName = mainEntity.getTags() + "-" + mainEntity.getLabel() + "导入模版";
        }
        String fullFileName = fileName + ".xlsx";

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
        String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
        response.setHeader("Content-Disposition", contentDisposition);
        response.setHeader("Content-Filename", fullFileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }


    /**
     * 主从结构导入功能
     * @param file
     */
    public void importMasterSlaveExcelRetData(MultipartFile file) {
        //存储主表
        Sheet mainTable = null;
        //存储从表list
        List<Sheet> slaveTableList = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            // 使用 WorkbookFactory 自动识别 .xls 或 .xlsx 格式
            Workbook workbook = WorkbookFactory.create(inputStream);

            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet indexSheet = workbook.getSheetAt(sheetIndex);
                String sheetName = indexSheet.getSheetName();
                if (sheetName.contains("数据源")) {
                    continue;
                }
                //拿出主表和从表的sheet
                Row row = indexSheet.getRow(0);//获取第一行
                Cell cell = row.getCell(1);//获取第二列
                String cellValue = ExcelPersonYXHelper.getCellValueAsString(cell);
                if ("主表".equals(cellValue)) {
                    mainTable = indexSheet;
                } else if ("从表".equals(cellValue)) {
                    slaveTableList.add(indexSheet);
                }
            }
            if (mainTable==null){
                throw new RuntimeException("没有找到对应的主表");
            }
            List<Map<String, Object>> mapList = addMapSheetTable(mainTable);//主表所有数据
            Map<String,List<Map<String, Object>>> slaveDate=new HashMap<>();
            for (Sheet sheet:slaveTableList){
                Row row = sheet.getRow(0);
                Cell cell = row.getCell(0);
                String entityName = ExcelPersonYXHelper.getCellValueAsString(cell);
                List<Map<String, Object>> mapList1 = addMapSheetTable(sheet);
                slaveDate.put(entityName,mapList1);
            }
            Row mainRow = mainTable.getRow(0);
            Cell cell = mainRow.getCell(0);
            //获取主表实体名字
            String entityName = ExcelPersonYXHelper.getCellValueAsString(cell);
            for (int i=0;i<mapList.size();i++){
                Map<String, Object> map = mapList.get(i);
                Object idValue = map.get("id主键");
                //判断当前这条数据是新增还是修改
                boolean isNewAdd=ObjectUtil.isEmpty(idValue)?true:false;

                EntityRecord entityRecord = saveImportExcel(isNewAdd,entityName, map, workbook);
                String mainName = entityRecord.getEntity().getIdField().getName();
                ID mainID = entityRecord.getFieldValue(mainName);
                //拿出主表id
                String mainId = mainID.getId();
                //查询从表是否有关联当前主表数据
                for (Map.Entry<String, List<Map<String, Object>>> entry : slaveDate.entrySet()) {
                    String slaveEntityName = entry.getKey();//从表实体名称
                    List<Map<String, Object>> slaveList = entry.getValue();//数据
                    //过滤当前主表数据 所关联的从表数据
                    List<Map<String, Object>> newSlaveList = slaveList.stream().filter(item -> {
                        Integer associatedMainTableTow = DataProcessingUtil.parseInteger(item.get("关联主表行"));
                        return associatedMainTableTow.equals(map.get("lineNumber"));
                    }).collect(Collectors.toList());
                    for (Map<String, Object> newSlave:newSlaveList){
                        //判断当前数据是新增 还是修改
                        Object slaveIdValue = newSlave.get("id主键");
                        //判断当前这条数据是新增还是修改
                        boolean slaveIsNewAdd=ObjectUtil.isEmpty(slaveIdValue)?true:false;
                        newSlave.put("主从关联Id",mainId);
                        saveImportExcel(slaveIsNewAdd,slaveEntityName, newSlave, workbook);

                    }
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace(); // 或者记录日志
            throw new RuntimeException("读取 Excel 文件失败", e);
        }


    }
    //获取sheet中数据
    public List<Map<String,Object>> addMapSheetTable(Sheet sheet) throws IOException {
        List<Map<String,Object>> resultData=new ArrayList<>();
        // 获取标题行（第二行）
        Row headerRow = sheet.getRow(1);
        if (headerRow == null) {
            throw new IOException("Excel 文件没有标题行");
        }
        Cell cell = headerRow.getCell(headerRow.getLastCellNum() - 1);
        //如果是最后一个标题是id主键  修改操作 否则 新增         true修改 false新增
        int lastColumnIndex = headerRow.getLastCellNum();
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row dataRow = sheet.getRow(i);
            if (dataRow == null) {
                continue; // 跳过空行
            }
            Map<String, Object> rowMap = new HashMap<>();//数据
            for (int j = 0; j < lastColumnIndex; j++) {
                Cell headerCell = headerRow.getCell(j);
                Cell dataCell = dataRow.getCell(j);

                if (headerCell == null || dataCell == null) {
                    continue;
                }
                String key = ExcelPersonYXHelper.getCellValueAsString(headerCell);
                Object value = ExcelPersonYXHelper.getCellValue(dataCell);
                rowMap.put(key, value);
            }
            int rowNum = dataRow.getRowNum();  // 获取当前行号 行号默认从0开始
            rowMap.put("lineNumber",rowNum+1);
            resultData.add(rowMap);
        }
        return resultData;
    }
    List<String> filterFieldType=Arrays.asList("Picture","File");
    //数据添加方法
    public EntityRecord saveImportExcel(Boolean isNewAdd,String entityName,Map<String,Object> dataMap,Workbook workbook) throws ParseException {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        EntityRecord entityRecord = pm.newRecord(entityName);
        Collection<Field> fieldSet = entity.getFieldSet();//取出实体所有字段
        //映射map用来存储字段 对应数据
        for (Map.Entry<String,Object> entry : dataMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            Optional<Field> first = fieldSet.stream().filter(item -> item.getLabel().equals(key)).findFirst();
            if (first.isPresent()) {
                //如果找到了 创建映射关系
                Field field = first.get();
                System.out.println(field.getName());
                FieldType type = field.getType();
                String typeName = type.getName();

                if (ObjectUtil.isNotEmpty(value)){
                    if (!filterFieldType.contains(typeName)){
                        //这里需要判断字段类型 拿出实际值

                        Object valueByLabel = ExcelPersonYXHelper.convertDataTypes(value, typeName, key, workbook);
                        String name = field.getName();
                        entityRecord.setFieldValue(name, valueByLabel);
                    }


                }
            }

        }
        EntityRecord resultEntityRecord;
        if (isNewAdd){//新增

            FormQueryResult formQueryResult = crudService.saveRecord(entityName, null, entityRecord);
            resultEntityRecord=formQueryResult.getFormData();
        }else{//修改
            resultEntityRecord= crudService.update(entityRecord);

        }
        return resultEntityRecord;
    }

    private static final List<String> MAIN_TABLE_FIELDS = Arrays.asList("车辆信息", "实际价格","花费费用");
    // 从表字段列表（配件信息）
    private static final List<String> SLAVE_TABLE_FIELDS = Arrays.asList("车辆配件", "配件消耗数量", "配件单价", "配件批号", "使用年限", "费用金额","工时费");
    // 材料费专属字段（含独立金额）
    private static final List<String> MATERIAL_EXCLUSIVE_FIELDS = Arrays.asList(
            "车辆配件", "配件消耗数量", "配件单价", "配件批号", "使用年限", "费用金额"
    );

    // 人工费专属字段（含独立金额）
    private static final List<String> LABOR_EXCLUSIVE_FIELDS = Arrays.asList("工时费");
    // 系统中实际的实体名称（替换为你的真实实体名）
    private static final String MAIN_ENTITY_NAME = "Vehicle_maintenance_records";
    private static final String SLAVE_ENTITY_NAME = "Vehicle_maintenance_cost";
    private static final String COST_TYPE_FIELD = "cost_type";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    public void importMasterSlaveExcelRetDatas(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new RuntimeException("工作表不存在");
            }

            // 关键修复：表头行索引=1（对应Excel第2行），数据行起始索引=2（对应Excel第3行）
            List<Map<String, Object>> allDataList = addMapSheetTables(
                    sheet,
                    1,  // headerRowNum：表头行索引（0-based）
                    2,  // dataStartRow：数据行起始索引（0-based）
                    sheet.getLastRowNum(),
                    evaluator
            );

            // 分离主表和从表数据
            List<Map<String, Object>> mainDataList = new ArrayList<>();
            Map<Integer, List<Map<String, Object>>> slaveDataMapByRow = new HashMap<>();

            for (Map<String, Object> dataMap : allDataList) {
                Integer lineNumber = (Integer) dataMap.get("lineNumber");
                if (lineNumber == null) continue;

                // 过滤主表字段
                Map<String, Object> mainData = filterTableFields(dataMap, MAIN_TABLE_FIELDS);
                boolean hasValidMainData = mainData.entrySet().stream()
                        .filter(entry -> !"lineNumber".equals(entry.getKey())
                                && !"id主键".equals(entry.getKey())
                                && !"关联主表行".equals(entry.getKey()))
                        .anyMatch(entry -> entry.getValue() != null
                                && !entry.getValue().toString().trim().isEmpty());

                if (hasValidMainData) {
                    mainDataList.add(mainData);
                }

                // 过滤从表字段
                Map<String, Object> slaveData = filterTableFields(dataMap, SLAVE_TABLE_FIELDS);
                boolean hasSlaveData = slaveData.entrySet().stream()
                        .anyMatch(entry -> entry.getValue() != null
                                && !entry.getValue().toString().trim().isEmpty());
                if (hasSlaveData) {
                    slaveDataMapByRow.computeIfAbsent(lineNumber, k -> new ArrayList<>()).add(slaveData);
                }
            }

            // 保存主表并关联从表
            for (Map<String, Object> mainData : mainDataList) {
                Integer lineNumber = (Integer) mainData.get("lineNumber");
                if (lineNumber == null) continue;

                Object mainIdValue = mainData.get("id主键");
                boolean isMainNew = ObjectUtils.isEmpty(mainIdValue);

                // 保存主表数据
                EntityRecord mainRecord = saveImportExcels(isMainNew, MAIN_ENTITY_NAME, mainData, workbook, evaluator);
                String mainIdFieldName = mainRecord.getEntity().getIdField().getName();
                ID mainId = mainRecord.getFieldValue(mainIdFieldName);
                String mainIdStr = mainId.getId();

                // 关联并保存从表数据
                List<Map<String, Object>> relatedSlaveData = slaveDataMapByRow.getOrDefault(lineNumber, Collections.emptyList());
                for (Map<String, Object> slaveData : relatedSlaveData) {
                    // 1. 处理材料费记录
                    Map<String, Object> materialData = new HashMap<>();
                    materialData.put("主从关联Id", mainIdStr); // 共用主从关联ID
                    materialData.put("id主键", null); // 强制新增

                    // 复制材料费专属字段
                    for (String field : MATERIAL_EXCLUSIVE_FIELDS) {
                        materialData.put(field, slaveData.get(field));
                    }
                    // 设置费用类型
                    materialData.put(COST_TYPE_FIELD, 2);
                    // 保存材料费记录
                    saveImportExcels(true, SLAVE_ENTITY_NAME, materialData, workbook, evaluator);

                    // 2. 处理人工费记录
                    Map<String, Object> laborData = new HashMap<>();
                    laborData.put("主从关联Id", mainIdStr); // 共用主从关联ID
                    laborData.put("id主键", null); // 强制新增

                    // 复制人工费专属字段
                    for (String field : LABOR_EXCLUSIVE_FIELDS) {
                        laborData.put(field, slaveData.get(field));
                    }
                    // 设置费用类型
                    laborData.put(COST_TYPE_FIELD, 1);
                    // 保存人工费记录
                    saveImportExcels(true, SLAVE_ENTITY_NAME, laborData, workbook, evaluator);
                }
            }

        } catch (IOException | ParseException e) {
            e.printStackTrace();
            throw new RuntimeException("Excel导入失败：" + e.getMessage(), e);
        }
    }

    /**
     * 提取工作表数据（修复版：正确读取表头和数据行）
     */
    public List<Map<String, Object>> addMapSheetTables(Sheet sheet, int headerRowNum, int dataStartRow, int dataEndRow, FormulaEvaluator evaluator) throws IOException {

        List<Map<String, Object>> resultData = new ArrayList<>();
        Row headerRow = sheet.getRow(headerRowNum);
        if (headerRow == null) {
            throw new IOException("标题行不存在，行号（Excel）：" + (headerRowNum + 1));
        }

        int lastColumnIndex = headerRow.getLastCellNum();
        for (int rowNum = dataStartRow; rowNum <= dataEndRow; rowNum++) {
            Row dataRow = sheet.getRow(rowNum);
            if (dataRow == null) continue;

            Map<String, Object> rowMap = new HashMap<>();
            boolean hasValidData = false;
            int currentExcelRow = rowNum + 1; // 转换为Excel行号

            for (int colNum = 0; colNum < lastColumnIndex; colNum++) {
                Cell headerCell = headerRow.getCell(colNum);
                Cell dataCell = dataRow.getCell(colNum);

                String key = getCellValueAsStrings(headerCell, evaluator);
                Object value = getCellValues(dataCell, evaluator);

                // 打印当前单元格信息（关键调试信息）
                System.out.printf("行（Excel）：%d，列：%d，表头：%s，值：%s%n",
                        currentExcelRow, colNum + 1, key, value);

                // 判断是否为有效数据
                if (value != null) {
                    String valueStr = value.toString().trim();
                    if (!valueStr.isEmpty()) {
                        hasValidData = true;
                    }
                }

                if (key != null && !key.isEmpty()) {
                    rowMap.put(key, value);
                }
            }

            // 添加有有效数据的行
            if (hasValidData) {
                rowMap.put("lineNumber", currentExcelRow); // 存储Excel行号
                resultData.add(rowMap);
            }
        }
        return resultData;
    }

    /**
     * 过滤目标表字段
     */
    private Map<String, Object> filterTableFields(Map<String, Object> dataMap, List<String> targetFields) {
        Map<String, Object> filteredMap = new HashMap<>();
        List<String> keepFields = new ArrayList<>(targetFields);
        keepFields.add("lineNumber");
        keepFields.add("关联主表行");
        keepFields.add("id主键");

        for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
            String fieldName = entry.getKey();
            if (keepFields.contains(fieldName)) {
                filteredMap.put(fieldName, entry.getValue());
            }
        }
        return filteredMap;
    }

    /**
     * 保存导入数据到实体表
     */
    public EntityRecord saveImportExcels(Boolean isNewAdd, String entityName, Map<String, Object> dataMap, Workbook workbook, FormulaEvaluator evaluator) throws ParseException {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        EntityRecord entityRecord = pm.newRecord(entityName);
        Collection<Field> fieldSet = entity.getFieldSet();

        // 原有逻辑：查询vehicleId和materialId（不变）
        String vehicleId = null;
        if (MAIN_ENTITY_NAME.equals(entityName)) {
            String carnumber = (String) dataMap.get("车辆信息");
            if (carnumber != null && !carnumber.trim().isEmpty()) {
                vehicleId = queryVehicle(carnumber);
            }
            entityRecord.setFieldValue("maintenance_type", 1);
        }

        String materialId = null;
        if (SLAVE_ENTITY_NAME.equals(entityName)) {
            String material = (String) dataMap.get("车辆配件");
            if (material != null && !material.trim().isEmpty()) {
                materialId = queryMaterial(material);
            }
        }

        // 遍历字段并设置值（核心修改：添加对cost_type的处理）
        for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            // 1. 专门处理费用类型字段（核心新增逻辑）
            if (COST_TYPE_FIELD.equals(key)) {
                Optional<Field> costTypeField = fieldSet.stream()
                        .filter(field -> field.getName().equals(COST_TYPE_FIELD)) // 按字段名匹配
                        .findFirst();
                if (costTypeField.isPresent() && value != null) {
                    // 设置费用类型值（2或1）
                    entityRecord.setFieldValue(COST_TYPE_FIELD, value);
                }
                continue; // 处理完毕，跳过后续逻辑
            }

            // 2. 处理其他字段（原有逻辑不变）
            Optional<Field> fieldOpt = fieldSet.stream()
                    .filter(field -> field.getLabel().equals(key))
                    .findFirst();

            if (fieldOpt.isPresent() && !ObjectUtils.isEmpty(value)) {
                Field field = fieldOpt.get();
                String fieldName = field.getName();

                if ("vehicle_id".equals(fieldName) && vehicleId != null) {
                    entityRecord.setFieldValue(fieldName, vehicleId);
                    continue;
                }

                if ("vehicle_material".equals(fieldName) && materialId != null) {
                    entityRecord.setFieldValue(fieldName, materialId);
                    continue;
                }

                if (!filterFieldType.contains(field.getType().getName())) {
                    Object convertedValue = convertDataTypes(value, field.getType().getName(), key);
                    entityRecord.setFieldValue(fieldName, convertedValue);
                }
            }
        }

        // 保存或更新记录（不变）
        return isNewAdd ?
                crudService.saveRecord(entityName, null, entityRecord).getFormData() :
                crudService.update(entityRecord);
    }

    public String queryVehicle(String carnumber) {
        String filter=String.format(" car_number='%s' ",carnumber);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicleId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }


    public String queryMaterial(String material) {
        String filter=String.format(" material_name='%s' ",material);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_material", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicle_materialId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }


    private Object convertDataTypes(Object value, String typeName, String fieldName) throws ParseException {
        if (value == null) return null;

        // 统一处理值为字符串的情况，兼容各种类型输入
        String valueStr = value.toString().trim();
        if (valueStr.isEmpty()) return null;

        try {
            String lowerTypeName = typeName.toLowerCase();
            switch (lowerTypeName) {
                // 整数类型处理
                case "int":
                case "integer":
                    // 先尝试直接转换为整数
                    try {
                        return Integer.parseInt(valueStr);
                    } catch (NumberFormatException e) {
                        // 若失败，尝试转换为double后取整（处理1.0、2.0等情况）
                        double num = Double.parseDouble(valueStr);
                        if (num % 1 == 0) { // 确认是整数（如1.0 -> 1）
                            return (int) num;
                        } else {
                            // 非整数（如1.5）则抛出异常
                            throw new NumberFormatException("值不是整数");
                        }
                    }

                // 长整数类型处理
                case "long":
                    return Long.parseLong(valueStr);

                // 浮点数类型处理
                case "double":
                    return Double.parseDouble(valueStr);
                case "float":
                    return Float.parseFloat(valueStr);

                // 高精度数字类型处理（支持千分符、百分比）
                case "money":
                case "bigdecimal":
                case "decimal":
                    // 1. 移除千分符（如"1,234.56" -> "1234.56"）
                    String cleanedValue = valueStr.replaceAll(",", "");

                    // 2. 处理可能的百分比（如折扣场景"95%" -> 0.95）
                    if (cleanedValue.endsWith("%")) {
                        cleanedValue = cleanedValue.replace("%", "");
                        return new BigDecimal(cleanedValue).divide(new BigDecimal(100));
                    }

                    // 3. 转换为BigDecimal（确保货币精度不丢失）
                    return new BigDecimal(cleanedValue);

                // 日期类型处理（兼容多种格式）
                case "date":
                    try {
                        // 优先尝试yyyy-MM-dd
                        return DATE_FORMAT.parse(valueStr);
                    } catch (ParseException e) {
                        // 兼容yyyy/MM/dd
                        SimpleDateFormat altFormat = new SimpleDateFormat("yyyy/MM/dd");
                        return altFormat.parse(valueStr);
                    }

                    // 日期时间类型处理（兼容多种格式）
                case "datetime":
                case "timestamp":
                    try {
                        // 优先尝试yyyy-MM-dd HH:mm:ss
                        SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        return datetimeFormat.parse(valueStr);
                    } catch (ParseException e1) {
                        try {
                            // 兼容yyyy/MM/dd HH:mm:ss
                            SimpleDateFormat altDatetimeFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                            return altDatetimeFormat.parse(valueStr);
                        } catch (ParseException e2) {
                            // 兼容纯日期格式，自动补充当前时间
                            Date date = DATE_FORMAT.parse(valueStr);
                            return addCurrentTimeToDate(date);
                        }
                    }

                    // 布尔类型处理（支持多种表达方式）
                case "boolean":
                    return isBooleanTrue(valueStr);

                // 字符串类型直接返回
                case "string":
                    return valueStr;

                // 未匹配类型默认按字符串处理
                default:
                    return valueStr;
            }
        } catch (NumberFormatException e) {
            throw new RuntimeException(
                    String.format("字段[%s]值[%s]无法转换为数字类型[%s]，请检查格式",
                            fieldName, value, typeName)
            );
        } catch (ParseException e) {
            throw new RuntimeException(
                    String.format("字段[%s]值[%s]无法转换为日期类型[%s]，支持格式: yyyy-MM-dd、yyyy/MM/dd、yyyy-MM-dd HH:mm:ss",
                            fieldName, value, typeName)
            );
        } catch (Exception e) {
            throw new RuntimeException(
                    String.format("字段[%s]值[%s]转换为类型[%s]失败: %s",
                            fieldName, value, typeName, e.getMessage())
            );
        }
    }

    // 辅助方法：为日期补充当前时间（用于纯日期转 datetime 场景）
    private Date addCurrentTimeToDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        // 获取当前时间的时分秒
        Calendar now = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY));
        calendar.set(Calendar.MINUTE, now.get(Calendar.MINUTE));
        calendar.set(Calendar.SECOND, now.get(Calendar.SECOND));

        return calendar.getTime();
    }

    // 辅助方法：判断布尔值（支持多种表达方式）
    private boolean isBooleanTrue(String value) {
        String lowerValue = value.toLowerCase();
        return "true".equals(lowerValue)
                || "是".equals(lowerValue)
                || "1".equals(lowerValue)
                || "yes".equals(lowerValue);
    }
    /**
     * 获取单元格值（支持公式和日期）
     */
    public static Object getCellValues(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) {
            return null;
        }

        CellType cellType = cell.getCellType();
        if (cellType == CellType.FORMULA) {
            cellType = evaluator.evaluate(cell).getCellType();
        }

        switch (cellType) {
            case STRING:
                String strValue = cell.getStringCellValue().trim();
                // 保留原始字符串（即使是空格也视为有效）
                return strValue.isEmpty() ? cell.getStringCellValue() : strValue;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    return DATE_FORMAT.format(date);
                } else {
                    // 强制将数值转为字符串，避免科学计数法
                    return new BigDecimal(cell.getNumericCellValue()).toPlainString();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case BLANK:
                return null;
            default:
                return null;
        }
    }

    /**
     * 单元格值转字符串
     */
    public static String getCellValueAsStrings(Cell cell, FormulaEvaluator evaluator) {
        Object value = getCellValues(cell, evaluator);
        return value != null ? value.toString() : "";
    }



    /**
     * 主从结构导出
     * @param excelExportEntities
     * @param generateTemplates
     * @param response
     * @throws IOException
     */
    public void exportMasterSlaveExcel(ListQueryRequestBody excelExportEntities, List<GenerateTemplate> generateTemplates,
                                       HttpServletResponse response) throws IOException {
        try {
            // 获取主表数据
            String entityName = excelExportEntities.getMainEntity();
            String fileNames = excelExportEntities.getFieldsList();
            String modelName = excelExportEntities.getModelName();
            List<String> fileNameList = Arrays.stream(fileNames.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
            QuerySchema querySchema = excelExportEntities.querySchema();
            List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, null);

            // 获取主表ID字段名
            String mainIdName = pm.getMetadataManager().getEntity(entityName).getIdField().getName();
            // 提取主表所有主键ID
            String mainIds = resultList.stream()
                    .map(item -> "'" + item.get(mainIdName).toString() + "'")
                    .collect(Collectors.joining(","));

            // 存储从表数据
            Map<String, List<Map<String,Object>>> slaveDataMap = new HashMap<>();

            // 查询每个从表的数据
            for (GenerateTemplate generateTemplate : generateTemplates) {
                String englishEntityName = generateTemplate.getEnglishEntityName();
                String fields = generateTemplate.getFields().stream().collect(Collectors.joining(","));
                Entity entity = pm.getMetadataManager().getEntity(englishEntityName);
                Field mainDetailField = entity.getMainDetailField(); // 主从关联字段
                String name = mainDetailField.getName(); // 主从关联字段的物理名
                String filter = String.format("%s IN (%s)", name, mainIds); // 查询条件
                QuerySchema slaveQuerySchema = excelExportEntities.querySchema();
                slaveQuerySchema.setMainEntity(englishEntityName);
                slaveQuerySchema.setFilter(filter);
                slaveQuerySchema.setSelectFields(fields+","+name);
                List<Map<String, Object>> mapList = crudService.queryListMap(slaveQuerySchema, null);


               // List<EntityRecord> entityRecords =  crudService.queryListRecord(englishEntityName, filter, null, null, null, null);
               slaveDataMap.put(englishEntityName, mapList);
            }
            // ------给从表的主从id换成 行号-------


            // 生成 Excel（主表和从表）
            generateExcel(generateTemplates,entityName, modelName, fileNameList, resultList, slaveDataMap, response);
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());

        }
    }


    //数据填入并生成excel
    public void generateExcel( List<GenerateTemplate> generateTemplates,String entityName,String modelName, List<String> fileNameList,
                               List<Map<String, Object>> exportData,Map<String, List<Map<String,Object>>> slaveDataMap, HttpServletResponse response) throws IOException {
        List<Map<String,Object>> allField=new ArrayList<>();
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field idField = entity.getIdField();
        String idFieldName = idField.getName();
        fileNameList.add(0, idFieldName);
        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel();
        LocalDateTime now = LocalDateTime.now();
        String timestamp =now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String fullFileName = fileName + "-" + timestamp + ".xlsx";

        // 设置响应类型
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

        String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
        String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
        response.setHeader("Content-Disposition", contentDisposition);

        response.setHeader("Content-Filename", fullFileName);
        //创建excel模版
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        //创建主表sheet
        SXSSFSheet sheet = workbook.createSheet(fileName);
        sheet.trackAllColumnsForAutoSizing();
        sheet.setDefaultColumnWidth(20);

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        CellStyle dataCellStyle = workbook.createCellStyle();
        dataCellStyle.setAlignment(HorizontalAlignment.CENTER);
        dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        //areal_decomposition
        //创建第一行 存储实体相关内容
        int rowNo=0;
        SXSSFRow rowKey = sheet.createRow(rowNo++);
        rowKey.setHeight((short) 400);
        rowKey.setHidden(true);
        rowKey.createCell(0).setCellValue(entity.getName());
        rowKey.createCell(1).setCellValue("主表");
        rowKey.createCell(2).setCellValue(entity.getEntityCode());
        Collection<Field> fieldSet1 = entity.getFieldSet();//当前实体中所有字段
        List<Map<String,Object>> fieldSet = ExcelPersonYXHelper.getEntityFields(entityName,modelName);
        allField.addAll(fieldSet);
        fieldSet1.stream().forEach(field -> {
            String name = field.getName(); // 提前获取 name

            // 检查 allField 中是否已存在相同 fieldName 的条目
            boolean exists = allField.stream()
                    .anyMatch(item -> {
                        Object fieldName = item.get("fieldName");
                        return name.equals(fieldName) && fileNameList.contains(fieldName);
                    });

            // 如果存在，跳过当前循环
            if (exists) {
                return;
            }
            // 否则，创建 map 并添加到 allField
            Map<String, Object> map = new HashMap<>();
            FieldType type = field.getType();
            map.put("fieldName", name);
            map.put("fieldLabel", field.getLabel());
            map.put("fieldType", type.getName());

            Set<Entity> referTo = field.getReferTo();
            if (!CollectionUtils.isEmpty(referTo)) {
                map.put("referenceName", referTo.iterator().next().getName());
            }
            allField.add(map);
        });
        //最终需要的所有字段
        List<Map<String, Object>> filterFileNameList = allField.stream()
                .filter(item -> {
                    String fieldName = String.valueOf(item.get("fieldName"));
                    return fileNameList.contains(fieldName);
                })
                .sorted((a, b) -> {
                    String aField = String.valueOf(a.get("fieldLabel"));
                    String bField = String.valueOf(b.get("fieldLabel"));
                    // 如果是 id，则排在后面
                    if ("id主键".equals(aField)) return 1;
                    if ("id主键".equals(bField)) return -1;
                    return 0;
                })
                .collect(Collectors.toList());

        Integer sheetIndex=0;


        sheetIndex= paddingData(sheetIndex,null,true,sheet,rowKey,rowNo,filterFileNameList, headerStyle, workbook, exportData, null,
                dataCellStyle, entityName, fileNameList);
        //创建从表sheet
        for (Map.Entry<String, List<Map<String,Object>>> entry : slaveDataMap.entrySet()) {
            String slaveEntityName = entry.getKey();
            List<Map<String,Object>> entityRecords = entry.getValue();//数据
            Entity slaveEntity = pm.getMetadataManager().getEntity(slaveEntityName);
            String filterName = slaveEntity.getTags() + "-" + slaveEntity.getLabel();
            SXSSFSheet slaveSheet = workbook.createSheet(filterName);
            //主键id
            Field idField1 = slaveEntity.getIdField();
            int slaveRowNo=0;
            SXSSFRow slaveRowKey = slaveSheet.createRow(slaveRowNo++);
            slaveRowKey.setHeight((short) 400);
            slaveRowKey.setHidden(true);
            slaveRowKey.createCell(0).setCellValue(slaveEntityName);
            slaveRowKey.createCell(1).setCellValue("从表");
            slaveRowKey.createCell(2).setCellValue(slaveEntity.getEntityCode());
            //
            Optional<GenerateTemplate> first = generateTemplates.stream().filter(itemFilter ->
                    itemFilter.getEnglishEntityName().equals(slaveEntityName)).findFirst();
            AtomicReference<List<String>> fields= new AtomicReference<>(new ArrayList<>());
            Collection<Field> slaveFieldSet = slaveEntity.getFieldSet();
            //定义需要导出的字段列
            List<Map<String,Object>> fieldListMap=new ArrayList<>();
            slaveFieldSet.stream().forEach(item->{
                Map<String,Object> fieldMap=new HashMap<>();
                if (first.isPresent()){
                    GenerateTemplate generateTemplate = first.get();
                    //从表所需要的字段
                    fields.set(generateTemplate.getFields());
                    String name = item.getName();
                    FieldType type = item.getType();
                    if (fields.get().contains(name)){
                        fieldMap.put("fieldName", name);
                        fieldMap.put("fieldLabel", item.getLabel());
                        fieldMap.put("fieldType", type.getName());

                        Set<Entity> referTo = item.getReferTo();
                        if (!CollectionUtils.isEmpty(referTo)) {
                            fieldMap.put("referenceName", referTo.iterator().next().getName());
                        }
                        fieldListMap.add(fieldMap);
                    }
                }

            });
            Map<String,Object> association=new HashMap<>();
            association.put("fieldLabel","关联主表行");
            Map<String,Object> idMap=new HashMap<>();
            idMap.put("fieldLabel",idField1.getLabel());
            idMap.put("fieldName",idField1.getName());
            idMap.put("fieldType",idField1.getType());
            fieldListMap.add(association);
            fieldListMap.add(idMap);
            paddingData(sheetIndex,entityName, false, slaveSheet, slaveRowKey, slaveRowNo, fieldListMap, headerStyle, workbook, exportData,entityRecords,dataCellStyle,slaveEntityName, fields.get());

        }




        workbook.write(response.getOutputStream());
        workbook.dispose();
        workbook.close();
    }
    //生成标题 填充数据
    public Integer paddingData(int sheetIndex,String mainEntityName,boolean isMainTable,SXSSFSheet sheet,SXSSFRow rowKey,int rowNo,
                               List<Map<String,Object>> filterFileNameList,CellStyle headerStyle,
                               SXSSFWorkbook workbook,List<Map<String,Object>> exportData,List<Map<String,Object>> slaveEntityRecord,
                               CellStyle dataCellStyle,String entityName,List<String> fileNameList ){
        //设置标题
        rowKey = sheet.createRow(rowNo++);
        for (int i = 0; i < filterFileNameList.size(); i++) {
            SXSSFCell cell = rowKey.createCell(i);
            cell.setCellValue(String.valueOf(filterFileNameList.get(i).get("fieldLabel")));//拿出标题
            cell.setCellStyle(headerStyle);
        }

        //获取 需要选择字段中的 所有值
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, fileNameList,null);
        //获取添加完值的字段集合
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();

        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
        }
        // 判断是否有下拉框值
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            // 获取下拉框的名称
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            // 循环创建sheet进行生成下拉选择的值
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                // 获取值
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName);
                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < filterFileNameList.size(); j++) {
                    Map<String, Object> map = filterFileNameList.get(j);
                    if(String.valueOf(map.get("fieldLabel")).equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                sheetIndex+=1;
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,sheet,false,sheetIndex,dropDownName,valueList,2, 10000, index,index);
            }
        }
        List<Sheet> dataSourceSheet=new ArrayList<>();
        //隐藏 数据源
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet1 = workbook.getSheetAt(i);
            dataSourceSheet.add(sheet1);
            String sheetName = sheet1.getSheetName();
            if (sheetName.contains("数据源")){
                workbook.setSheetHidden(i, true);
            }
        }
        if (isMainTable){//主表 填充逻辑
            //填充数据
            for (int i = 0; i < exportData.size(); i++) {
                int actualLineNumber=i + rowNo;
                SXSSFRow row = sheet.createRow(actualLineNumber);
                Map<String, Object> rowData = exportData.get(i);
                for (int j = 0; j < filterFileNameList.size(); j++) {
                    Map<String,Object> field = filterFileNameList.get(j);
                    String name = String.valueOf(field.get("fieldName"));
                    Object value = rowData.get(name);
                    SXSSFCell cell = row.createCell(j);
                    //填入数据
                    cell.setCellValue(ExcelPersonYXHelper.processValue(value,null,null));
                    //样式
                    cell.setCellStyle(dataCellStyle);
                }
                rowData.put("lineNumber", actualLineNumber);

            }
        }else{//从表填充逻辑
            Entity entity = pm.getMetadataManager().getEntity(entityName);
            String name = entity.getMainDetailField().getName();//中从关联字段名字
            //获取主表的字段名字
            Entity mainEntity = pm.getMetadataManager().getEntity(mainEntityName);
            String mainIdName = mainEntity.getIdField().getName();
            for (int i = 0; i < slaveEntityRecord.size(); i++) {
                Map<String,Object> entityRecord = slaveEntityRecord.get(i);
                Object fieldValue = entityRecord.get(name);
                String idValue="";
                if(fieldValue instanceof IDName){
                    idValue  = ((IDName) fieldValue).getId().getId();
                }
                Object finalValue=StringUtils.isEmpty(idValue) ? fieldValue:idValue;
                Optional<Map<String, Object>> first = exportData.stream().filter(item -> {
                    return item.get(mainIdName).equals(finalValue);
                }).findFirst();
                if (first.isPresent()){
                    Map<String, Object> map = first.get();//对应主表的数据
                    int actualLineNumber=i + rowNo;
                    SXSSFRow row = sheet.createRow(actualLineNumber);
                    for (int j = 0; j < filterFileNameList.size(); j++) {
                        Map<String,Object> field = filterFileNameList.get(j);
                        String fieldLabel = String.valueOf(field.get("fieldLabel"));
                        if ("关联主表行".equals(fieldLabel)){
                            Object value = map.get("lineNumber");
                            SXSSFCell cell = row.createCell(j);
                            //填入数据
                            cell.setCellValue(ExcelPersonYXHelper.processValue(value,null,null));
                            //样式
                            cell.setCellStyle(dataCellStyle);
                        }else{
                            String name1 = String.valueOf(field.get("fieldName"));
                            Object value = entityRecord.get(name1);
                            Field field1 = entity.getField(name1);
                            String resultValue=ExcelPersonYXHelper.processValue(value, field1, dropDownMap);
                            SXSSFCell cell = row.createCell(j);

                            cell.setCellValue(resultValue);
                            //样式
                            cell.setCellStyle(dataCellStyle);
                        }


                    }
                    //


                }


            }

        }

        // 遍历所有列，自动调整列宽以适配标题内容
        for (int i = 0; i < filterFileNameList.size(); i++) {
            String fieldLabel = (String) filterFileNameList.get(i).get("fieldLabel");
            if (StringUtils.isEmpty(fieldLabel)){
                continue;
            }
            // 计算字符数（中英文混合处理）
            int charCount = countChineseChars(fieldLabel) * 2 + (fieldLabel.length() - countChineseChars(fieldLabel)) * 1;

            // 设置列宽（1 字符 ≈ 256 单位）
            int columnWidth = Math.max(20 * 256, charCount * 256); // 最小宽度为 20 字符
            sheet.setColumnWidth(i, columnWidth);
        }
        //隐藏最后一列
        int maxColumnCount = 0;
        for (Row row : sheet) {
            if (row.getLastCellNum() > maxColumnCount) {
                maxColumnCount = row.getLastCellNum();
            }
        }
        if (maxColumnCount > 0) {
            sheet.setColumnHidden(maxColumnCount - 1, true);
        }

        return sheetIndex;
    }


    // 统计字符串中的中文字符数量
    private int countChineseChars(String str) {
        int count = 0;
        for (char c : str.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS) {
                count++;
            }
        }
        return count;
    }


}

