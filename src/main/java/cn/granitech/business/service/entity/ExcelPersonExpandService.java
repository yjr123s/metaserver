package cn.granitech.business.service.entity;

import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.person.ExcelPersonYXHelper;
import cn.granitech.util.person.entity.ReferenceDataQuery;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Excel拓展类
 */
@Service
public class ExcelPersonExpandService extends ExcelPersonService {
    // 工资明细下载模版 需要排除的字段
    private List<String> excludeField = Arrays.asList("payable_amount", "the_amount_payable", "card_number", "card_bank",
            "payment_ratio", "party_dues_payment_base", "monthly_payment_of_party_dues", "actual_amount","title","distribution_month"
            ,"payment_date","affiliated_unit","user_id");
    // 排序字段
    private Map<String, Object> sortMap = new HashMap<>();
    private Map<String,Object> returnSortMap=new HashMap<>();

    // 使用静态初始化块（如果数据是静态的）
    private static final List<Map<String, String>> tagDowList;

    static {
        tagDowList = new ArrayList<>();

        Map<String, String> tagDow1 = new HashMap<>();
        tagDow1.put("label", "是");
        tagDow1.put("value", "是");

        Map<String, String> tagDow2 = new HashMap<>();
        tagDow2.put("label", "否");
        tagDow2.put("value", "否");

        tagDowList.add(tagDow1);
        tagDowList.add(tagDow2);
    }
    {
        sortMap.put("employee_id", 1);
        sortMap.put("payroll_status", 2);
        /****/
        returnSortMap.put("employee_id", 1);
        returnSortMap.put("title", 2);

        returnSortMap.put("distribution_month", 3);
        returnSortMap.put("payment_date", 4);
        returnSortMap.put("payroll_status", 5);

    }


    /*工资明细下载模版功能*/
    public void partyFeePaymentDownloadExcelTemplate(String entityName, List<String> fields,
                                                     HttpServletRequest request,
                                                     HttpServletResponse response) {
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, fields, null);
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        List<Map<String, Object>> afterFilteringFieldList = fieldList.stream()
                .filter(item -> !excludeField.contains(item.get(ExcelPersonYXHelper.ENTITY_NAME))
                        && !ExcelPersonYXHelper.SYSTEM_FIELDS.contains(item.get(ExcelPersonYXHelper.ENTITY_NAME)))
                .sorted(Comparator.comparingInt(o -> {
                    Object fieldNameObj = o.get(ExcelPersonYXHelper.ENTITY_NAME);
                    String fieldName = fieldNameObj != null ? fieldNameObj.toString() : "";
                    return (int) sortMap.getOrDefault(fieldName, Integer.MAX_VALUE); // 未定义的字段排在最后
                }))
                .collect(Collectors.toList());


        excelEntityFieldType.put(ExcelPersonYXHelper.FIELD_LIST, afterFilteringFieldList);

        defineTheHeaderDownloadTheTemplate(entityName, excelEntityFieldType, response);
    }

    //定义表头下载模版方法
    public void defineTheHeaderDownloadTheTemplate(String entityName, Map<String, Object> excelEntityFieldType, HttpServletResponse response) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        // 创建导入数据的工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        // 设置导入数据的工作簿名称
        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) + "数据导入模板");
        // 列宽
        importDataSheet.setDefaultColumnWidth(20);

        // 创建样式
        CellStyle hssfStyle = workbook.createCellStyle();
        hssfStyle.setFillForegroundColor((short) 70);
        hssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        DataFormat dataFormat = workbook.createDataFormat();
        hssfStyle.setDataFormat(dataFormat.getFormat("@"));
        hssfStyle.setAlignment(HorizontalAlignment.CENTER);
        //垂直居中
        hssfStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // 添加边框
        hssfStyle.setBorderTop(BorderStyle.THIN);
        hssfStyle.setBorderBottom(BorderStyle.THIN);
        hssfStyle.setBorderLeft(BorderStyle.THIN);
        hssfStyle.setBorderRight(BorderStyle.THIN);

        // 创建类型行样式（第一行）
        CellStyle typeRowStyle = workbook.createCellStyle();
        typeRowStyle.setAlignment(HorizontalAlignment.CENTER);
        typeRowStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        typeRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        //垂直居中
        typeRowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // 添加边框
        typeRowStyle.setBorderTop(BorderStyle.THIN);
        typeRowStyle.setBorderBottom(BorderStyle.THIN);
        typeRowStyle.setBorderLeft(BorderStyle.THIN);
        typeRowStyle.setBorderRight(BorderStyle.THIN);

        // 先查询工资项目中每个字段的类型
        String filter = String.format("status = %d", 1);
        QuerySchema querySchema = new QuerySchema();
        querySchema.setFilter(filter);
        querySchema.setMainEntity("Salary_item");
        querySchema.setSelectFields("project_name,withholding_type");
        List<Map<String, Object>> salaryItemRecords = crudService.queryListMap(querySchema, null);

        // 获取字段集合
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        addExtraFields(fieldList);

        // 创建类型行（第一行）和标题行（第二行）
        int rowNo = 0;
        Row typeRow = importDataSheet.createRow(rowNo++); // 类型行
        Row titleRow = importDataSheet.createRow(rowNo++); // 标题行

        // 定义下拉数据源内容
        Map<String, List<Map<String, String>>> dropDownMap = new HashMap<>();

        // 首先确定每个字段的类型并记录列索引
        Map<String, List<Integer>> typeColumnMap = new LinkedHashMap<>();

        // 按照类型分组字段
        for (int i = 0; i < fieldList.size(); i++) {
            Map<String, Object> fieldMap = fieldList.get(i);

            String fieldType = determineFieldType(salaryItemRecords, fieldMap);
            if ("未知类型".equals(fieldType)){
                continue;
            }
            if (!typeColumnMap.containsKey(fieldType)) {
                typeColumnMap.put(fieldType, new ArrayList<>());
            }
            typeColumnMap.get(fieldType).add(i);
            fieldMap.put("withholding_type",fieldType);

            // 收集下拉框数据
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)),
                        (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
        }

        //排序类型
        typeColumnMap = typeColumnMap.entrySet()
                .stream()
                .sorted((e1, e2) -> {
                    // 定义排序优先级
                    return Integer.compare(getSortOrder(e1.getKey()), getSortOrder(e2.getKey()));
                })
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new // 保持排序后的顺序
                ));

        // 重新排序字段，使相同类型的字段连续排列
        List<Map<String, Object>> reorderedFieldList = new ArrayList<>();
        List<Integer> originalToNewIndexMap = new ArrayList<>(fieldList.size());
        for (int i = 0; i < fieldList.size(); i++) {
            originalToNewIndexMap.add(-1);
        }

        int currentIndex = 0;
        for (Map.Entry<String, List<Integer>> entry : typeColumnMap.entrySet()) {
            String type = entry.getKey();
            List<Integer> indices = entry.getValue();

            // 如果不是空格类型，添加小计字段
            if ("发放".equals(type) || "扣费".equals(type)) {
                Map<String, Object> subtotalField = new HashMap<>();
                subtotalField.put(ExcelPersonYXHelper.FIELD_LABEL, type + "小计");
                subtotalField.put("withholding_type", type);
                subtotalField.put("isSubtotal", true);
                reorderedFieldList.add(subtotalField);
                currentIndex++;
            }

            for (Integer index : indices) {
                reorderedFieldList.add(fieldList.get(index));
                originalToNewIndexMap.set(index, currentIndex);
                currentIndex++;
            }
        }

        // 重新创建类型行和标题行
        importDataSheet.removeRow(typeRow);
        importDataSheet.removeRow(titleRow);
        rowNo = 0;
        typeRow = importDataSheet.createRow(rowNo++);
        titleRow = importDataSheet.createRow(rowNo++);

        // 重新设置标题行
        for (int i = 0; i < reorderedFieldList.size(); i++) {
            Map<String, Object> fieldMap = reorderedFieldList.get(i);
            Cell titleCell = titleRow.createCell(i);
            titleCell.setCellValue(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)));
            titleCell.setCellStyle(hssfStyle);
        }

        // 创建类型行的合并单元格
        currentIndex = 0;
        for (Map.Entry<String, List<Integer>> entry : typeColumnMap.entrySet()) {
            String fieldType = entry.getKey();
            List<Integer> indices = entry.getValue();
            int startCol = currentIndex;
            int endCol = currentIndex + indices.size() - 1;

            // 设置类型单元格
            Cell typeCell = typeRow.createCell(startCol);
            typeCell.setCellValue(fieldType);
            typeCell.setCellStyle(typeRowStyle);

            //发放和扣费需要加小计字段
            if (" ".equals(fieldType)) {
                // 对于空格类型，为每个字段单独创建合并单元格
                for (int i = 0; i < indices.size(); i++) {
                    // 先确保标题行有单元格
                    Cell titleCell = titleRow.getCell(currentIndex);
                    if (titleCell == null) {
                        titleCell = titleRow.createCell(currentIndex);
                        titleCell.setCellStyle(hssfStyle);
                    }

                    // 合并当前列的第一行和第二行
                    CellRangeAddress mergedRegion = new CellRangeAddress(0, 1, currentIndex, currentIndex);
                    importDataSheet.addMergedRegion(mergedRegion);
                    setBorderStyle(BorderStyle.THIN, mergedRegion, importDataSheet);

                    // 将标题行的值复制到类型行
                    String titleValue = titleCell.getStringCellValue();
                    typeCell.setCellValue(titleValue);

                    // 清空标题行的值
                    titleCell.setCellValue("");

                    // 移动到下一列
                    currentIndex++;

                    // 为下一列创建新的类型单元格
                    if (i < indices.size() - 1) {
                        typeCell = typeRow.createCell(currentIndex);
                        typeCell.setCellStyle(typeRowStyle);
                    }
                }

            } else {
                if ("发放".equals(fieldType) || "扣费".equals(fieldType)) {
                    endCol += 1; // 小计字段占一列
                }

                // 如果该类型有多个字段或包含小计字段，合并单元格
                if (endCol > startCol) {
                    CellRangeAddress mergedRegion = new CellRangeAddress(0, 0, startCol, endCol);
                    importDataSheet.addMergedRegion(mergedRegion);
                    setBorderStyle(BorderStyle.THIN, mergedRegion, importDataSheet);
                }
                currentIndex = endCol + 1;

            }
        }
        // 设置下拉框（从第三行开始，因为前两行是类型和标题）
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                List<Map<String, String>> valueList = dropDownMap.get(dropDownName.trim());

                // 找到下拉框对应的列索引（使用新的列索引）
                int colIndex = -1;
                for (int j = 0; j < fieldList.size(); j++) {
                    Map<String, Object> fieldMap = fieldList.get(j);
                    if (String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)).trim().equals(dropDownName)) {
                        colIndex = originalToNewIndexMap.get(j);
                        break;
                    }
                }

                if (colIndex >= 0) {
                    ExcelPersonYXHelper.createDropDownList(workbook, importDataSheet, true, (i + 1),
                            dropDownName, valueList, 2, 10000, colIndex, colIndex);
                }
            }
        }

        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel() + "导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);
            response.setHeader("Content-Filename", fullFileName);

            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            log.error("模版生成失败", e);
        } finally {
            try {
                workbook.close();
            } catch (Exception e) {
                log.error("关闭工作簿失败", e);
            }
        }
    }

    public void addExtraFields(List<Map<String,Object>> fieldList) {
        Map<String, Object> idCarMap=new HashMap<>();
        idCarMap.put(ExcelPersonYXHelper.FIELD_NAME, "idCar");
        idCarMap.put(ExcelPersonYXHelper.FIELD_LABEL, "身份证号");
        fieldList.add(1,idCarMap);
        Map<String, Object> departmentMap=new HashMap<>();
        departmentMap.put(ExcelPersonYXHelper.FIELD_NAME, "department");
        departmentMap.put(ExcelPersonYXHelper.FIELD_LABEL, "处科室");
        fieldList.add(2,departmentMap);
    }

    // 自定义排序顺序方法
    private int getSortOrder(String key) {
        switch (key) {
            case " ":           return 1;
            case "发放":         return 2;
            case "扣费":         return 3;
            case "其他":         return 4;
            default:
                if ("其他类型".equals(key)) {
                    return 5;
                }
                if("主键".equals(key)){
                    return 6;

                }
                return 7;
        }
    }
    List<String> specialFields=Arrays.asList("employee_id","payroll_status","idCar","department");
    // 需要实现的方法：根据字段信息确定字段类型
    private String determineFieldType(List<Map<String, Object>> salaryItemRecords, Map<String, Object> fieldMap) {
        String fieldName = String.valueOf(fieldMap.get("name"));
        if (specialFields.contains(fieldName)) {
            return " ";
        }
        Optional<Map<String, Object>> first = salaryItemRecords.stream()
                .filter(item -> item.get("project_name").equals(fieldMap.get("label"))).findFirst();
        if (first.isPresent()) {
            Map<String, Object> entityRecord = first.get();
            Object withholdingType = entityRecord.get("withholding_type");
            return ExcelPersonYXHelper.processValue(withholdingType, null, null);
        }
        return "未知类型";
    }

    /**
     * 合并单元格设置边框
     * @param borderStyle 边框样式
     * @param cellRangeTitle 单元格范围
     * @param sheet 工作表
     */
    private void setBorderStyle(BorderStyle borderStyle, CellRangeAddress cellRangeTitle, Sheet sheet){
        RegionUtil.setBorderBottom(borderStyle, cellRangeTitle, sheet);//下边框
        RegionUtil.setBorderLeft(borderStyle, cellRangeTitle, sheet);//左边框
        RegionUtil.setBorderRight(borderStyle, cellRangeTitle, sheet);//右边框
        RegionUtil.setBorderTop(borderStyle, cellRangeTitle, sheet);//上边框
    }
    public Map<String,Object> partyFeePaymentImportExcelRetData(String entityName, String title,
                                                                String distributionMonth, Date paymentDate,
                                                                Boolean isDirectlyImport, MultipartFile file){
        List<Map<String, Object>> resultListMap = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            // 使用 WorkbookFactory 自动识别 .xls 或 .xlsx 格式
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表

            // 获取标题行（第二行）
            Row headerRow = sheet.getRow(1);
            if (headerRow == null) {
                throw new IOException("Excel 文件没有标题行");
            }

            // 处理合并单元格的标题
            List<String> headers = new ArrayList<>();
            int lastColumnIndex = headerRow.getLastCellNum();

            for (int j = 0; j < lastColumnIndex; j++) {
                Cell headerCell = headerRow.getCell(j);
                if (headerCell == null) {
                    headers.add("");
                    continue;
                }

                String headerValue = ExcelPersonYXHelper.getCellValueAsString(headerCell);

                // 如果标题行为空，检查是否在合并区域内
                if (StringUtils.isBlank(headerValue)) {
                    // 检查单元格是否在合并区域内
                    for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
                        CellRangeAddress mergedRegion = sheet.getMergedRegion(i);
                        if (mergedRegion.isInRange(headerCell.getRowIndex(), headerCell.getColumnIndex())) {
                            // 获取合并区域的第一行第一列的值
                            Row firstRow = sheet.getRow(mergedRegion.getFirstRow());
                            Cell firstCell = firstRow.getCell(mergedRegion.getFirstColumn());
                            headerValue = ExcelPersonYXHelper.getCellValueAsString(firstCell);
                            break;
                        }
                    }
                }

                headers.add(headerValue);
            }

            Cell cell = headerRow.getCell(headerRow.getLastCellNum() - 1);
            String cellValueAsString = ExcelPersonYXHelper.getCellValueAsString(cell);
            // 如果是最后一个标题是id主键  修改操作 否则 新增         true修改 false新增
            boolean isSaveOrUpdate = "id主键".equals(cellValueAsString) ? true : false;

            //*------------------------*//*
            // 用来计算缴纳基数
            BigDecimal plusSum = BigDecimal.ZERO;
            BigDecimal reductionSum = BigDecimal.ZERO;
            // 应发放总金额
            BigDecimal payableAmount = BigDecimal.ZERO;
            // 扣发总金额
            BigDecimal totalAmountWithheld = BigDecimal.ZERO;
            // 缴纳比例
            String paymentRatio = null;

            // 每月缴纳党费金额
            BigDecimal monthlyPaymentOfPartyDues = BigDecimal.ZERO;
            // 每月党费缴纳基数
            BigDecimal partyDuesPaymentBase = BigDecimal.ZERO;
            // 查询项目管理 过滤类型
            List<EntityRecord> entityRecords = crudService.queryListRecord("Salary_item", null, null, null, null, "project_name", "withholding_type");
            // 应发字段
            List<String> payrollFieldPayable = new ArrayList<>();
            // 扣发字段
            List<String> withholdingSalaryFields = new ArrayList<>();
            entityRecords.stream().forEach(entityRecord -> {
                String project_name = entityRecord.getFieldValue("project_name");// 字段label
                Integer withholding_type = entityRecord.getFieldValue("withholding_type");// 字段类型 1发放 2扣缴
                if (withholding_type == 1) {
                    payrollFieldPayable.add(project_name);
                } else if (withholding_type == 2) {
                    withholdingSalaryFields.add(project_name);
                }
            });

            // 遍历数据行（从第三行开始）
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row dataRow = sheet.getRow(i);
                if (dataRow == null) {
                    continue; // 跳过空行
                }
                Map<String, Object> rowMap = new HashMap<>();
                try {
                    for (int j = 0; j < lastColumnIndex; j++) {
                        Cell dataCell = dataRow.getCell(j);

                        if (dataCell == null) {
                            continue;
                        }

                        String key = headers.get(j); // 使用处理后的标题
                        Object value = ExcelPersonYXHelper.getCellValue(dataCell);

                        // 计算操作
                        // 应发工资
                        if (payrollFieldPayable.contains(key)) {
                            // 累加
                            BigDecimal bigDecimal = BigDecimal.valueOf(Double.parseDouble(value.toString()));
                            payableAmount = payableAmount.add(bigDecimal);
                            if (key.equals("职务工资") || key.equals("级别工资") ||
                                    key.equals("工作津贴") || key.equals("生活补贴")) {
                                plusSum = plusSum.add(bigDecimal);
                            }
                        }
                        // 扣发
                        if (withholdingSalaryFields.contains(key)) {
                            // 累加
                            BigDecimal bigDecimal = BigDecimal.valueOf(Double.parseDouble(value.toString()));
                            totalAmountWithheld = totalAmountWithheld.add(bigDecimal);
                            if (key.equals("个人所得税") || key.equals("养老保险") ||
                                    key.equals("职业年金") || key.equals("住房公积金") || key.equals("医疗保险")) {
                                reductionSum = reductionSum.add(bigDecimal);
                            }
                        }
                        // 人员
                        if (key.equals("人员")) {
                            Object valueByLabel = ExcelPersonYXHelper.convertDataTypes(value, "Reference", key, workbook);
                            EntityRecord entityRecord = crudService.queryOneRecord("Salary_user", String.format("salary_userId = '%s' ", valueByLabel), null, null, "salary_card_bank", "salary_card_number");
                            rowMap.put("所属单位", entityRecord.getFieldValue("affiliated_unit"));
                            rowMap.put("工资卡银行", entityRecord.getFieldValue("salary_card_bank"));
                            rowMap.put("工资卡号", entityRecord.getFieldValue("salary_card_number"));
                        }
                        rowMap.put(key, value);
                    }
                    // 计算
                    rowMap.put("应发放金额", payableAmount);
                    rowMap.put("实际发放金额", payableAmount.subtract(totalAmountWithheld));
                    partyDuesPaymentBase = plusSum.subtract(reductionSum);
                    // 每月党费缴纳基数
                    if (partyDuesPaymentBase.compareTo(BigDecimal.ZERO) <= 0) {
                        monthlyPaymentOfPartyDues = BigDecimal.ZERO;
                    } else if (partyDuesPaymentBase.compareTo(new BigDecimal("3000")) < 0) {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.005")); // 0.5%
                        paymentRatio = "0.5%";
                    } else if (partyDuesPaymentBase.compareTo(new BigDecimal("5000")) < 0) {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.01")); // 1%
                        paymentRatio = "1%";
                    } else if (partyDuesPaymentBase.compareTo(new BigDecimal("10000")) < 0) {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.015")); // 1.5%
                        paymentRatio = "1.5%";
                    } else if (partyDuesPaymentBase.compareTo(new BigDecimal("15000")) < 0) {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.02")); // 2%
                        paymentRatio = "2%";
                    } else if (partyDuesPaymentBase.compareTo(new BigDecimal("20000")) < 0) {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.025")); // 2.5%
                        paymentRatio = "2.5%";
                    } else {
                        monthlyPaymentOfPartyDues = partyDuesPaymentBase.multiply(new BigDecimal("0.03")); // 3%
                        paymentRatio = "3%";
                    }
                    // 四舍五入
                    monthlyPaymentOfPartyDues = monthlyPaymentOfPartyDues.setScale(0, RoundingMode.HALF_UP);
                    rowMap.put("每月缴纳党费金额", monthlyPaymentOfPartyDues);
                    rowMap.put("每月党费缴纳基数", partyDuesPaymentBase);
                    rowMap.put("缴纳比例", paymentRatio);
                    rowMap.put("1-6月应缴纳金额", monthlyPaymentOfPartyDues.multiply(new BigDecimal(6)));
                    // 判断是否 直接添加到数据库
                    if (isDirectlyImport) {
                        saveOrUpdateSalaryDetailsImportExcel(title,distributionMonth,paymentDate,entityName, rowMap, workbook, isSaveOrUpdate);
                    } else {
                        // 返回数据
                        Map<String, Object> resultMap = saveImportExcelMap(entityName, rowMap, workbook);
                        resultMap.put("title",title);
                        resultMap.put("distribution_month",distributionMonth);
                        resultMap.put("payment_date",paymentDate);
                        resultListMap.add(resultMap);
                    }
                } catch (Exception e) {
                    String errorMsg = e.getMessage();
                    log.error(errorMsg);
                    e.printStackTrace();
                    throw new RuntimeException("第"+i+1+"行"+rowMap.get("人员")+"-数据项不正确,请检查!");
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // 或者记录日志
            throw new RuntimeException("读取 Excel 文件失败", e);
        }
        Map<String,Object> resultMap=new HashMap<>();
        if (!CollectionUtils.isEmpty(resultListMap)){
            //列表需要显示的字段
            List<Map<String,Object>> fieldMapping=new ArrayList<>();
            Map<String, Object> map = resultListMap.get(0);
            Entity entity = pm.getMetadataManager().getEntity(entityName);
            Collection<Field> fieldSet = entity.getFieldSet();
            for (Field field : fieldSet) {
                String name = field.getName();
                if (map.get(name)!=null){
                    Map<String,Object> fieldMap = new HashMap<>();
                    fieldMap.put(name,field.getLabel());
                    fieldMapping.add(fieldMap);
                }
            }

            resultMap.put("resultList", resultListMap);
            resultMap.put("fieldMapping",sortFieldMapping(fieldMapping));
        }
        return resultMap;
    }


    public List<Map<String, Object>> sortFieldMapping(List<Map<String, Object>> fieldMapping) {
        return fieldMapping.stream()
                .sorted(Comparator.comparingInt(map -> {
                    String key = map.keySet().iterator().next();
                    return (int) returnSortMap.getOrDefault(key, Integer.MAX_VALUE); // 默认放最后
                }))
                .collect(Collectors.toList());
    }
    public void saveOrUpdateSalaryDetailsImportExcel(String title,String distributionMonth, Date paymentDate,String entityName, Map<String, Object> dataMap, Workbook workbook, boolean isSaveOrUpdate) throws ParseException {
        EntityRecord entityRecord = pm.newRecord(entityName);
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Collection<Field> fieldSet = entity.getFieldSet();// 取出实体所有字段
        // 映射map用来存储字段 对应数据
        for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            Optional<Field> first = fieldSet.stream().filter(item -> item.getLabel().equals(key)).findFirst();
            if (first.isPresent()) {
                // 如果找到了 创建映射关系
                Field field = first.get();
                FieldType type = field.getType();
                String typeName = type.getName();

                if (ObjectUtil.isNotEmpty(value)) {
                    if (!filterFieldType.contains(typeName)) {
                        // 这里需要判断字段类型 拿出实际值

                        Object valueByLabel = ExcelPersonYXHelper.convertDataTypes(value, typeName, key, workbook);
                        String name = field.getName();
                        entityRecord.setFieldValue(name, valueByLabel);
                    }
                }
            }

        }
        entityRecord.setFieldValue("title",title);
        entityRecord.setFieldValue("distribution_month",distributionMonth);
        entityRecord.setFieldValue("payment_date",paymentDate);
        Object fieldValue = entityRecord.getFieldValue(entity.getIdField().getName());
        // 添加数据
        if (isSaveOrUpdate && !ObjectUtils.isEmpty(fieldValue)) {// 修改操作
            crudService.updateRecord(entityRecord);
        } else {// 新增操作
            // 判断数据是否重复
            String employeeId = entityRecord.getFieldValue("employee_id");
            String filter = String.format("employee_id = '%s' and distribution_month = '%s'", employeeId, distributionMonth);
            List<EntityRecord> entityRecords = crudService.queryListRecord("Salary_details", filter, null, null, null, "salary_detailsId");
            if (CollectionUtils.isEmpty(entityRecords)) {
                crudService.saveRecord(entityName, null, entityRecord);
            } else {
                entityRecord.setFieldValue("salary_detailsId", entityRecords.get(0).getFieldValue("salary_detailsId"));
                crudService.updateRecord(entityRecord);
            }
        }
    }

    /*工资明细导出功能*/
    public void salaryDetailsExportExcel(ListQueryRequestBody excelExportEntities, HttpServletResponse response) throws IOException {
        String entityName = excelExportEntities.getMainEntity();
        String fileNames = excelExportEntities.getFieldsList();
        String modelName = excelExportEntities.getModelName();
        List<String> fileNameList = Arrays.stream(fileNames.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
        // 自定义标题名称
        Map<String, Object> customTitleMap = new HashMap<>();
        QuerySchema querySchema = excelExportEntities.querySchema();
        List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, null);

        List<FilterItem> items = excelExportEntities.getFilter().getItems();

        Optional<FilterItem> distributionMonth = items.stream()
                .filter(item -> "distribution_month".equals(item.getFieldName()))
                .findFirst();

        distributionMonth.ifPresent(filterItem -> {
            String value = filterItem.getValue();
            String[] split = value.split(",");

            resultList.forEach(item -> {
                try {
                    Object duesObj = item.get("monthly_payment_of_party_dues");
                    if (ObjectUtils.isEmpty(duesObj)) {
                        item.put("the_amount_payable", BigDecimal.ZERO);
                        return;
                    }
                    String title;
                    if (split.length == 1) {
                        title = split[0] + "应缴纳金额";
                    } else {
                        title = split[0] + "至" + split[split.length - 1] + "应缴纳金额";
                    }
                    customTitleMap.put("the_amount_payable", title);
                    BigDecimal monthlyPaymentOfPartyDues = (BigDecimal) duesObj;
                    BigDecimal theAmountPayable = monthlyPaymentOfPartyDues.multiply(BigDecimal.valueOf(split.length));
                    item.put("the_amount_payable", theAmountPayable);
                } catch (NumberFormatException e) {
                    item.put("the_amount_payable", BigDecimal.ZERO);
                }
            });
        });

        generateExcel(customTitleMap, entityName, modelName, fileNameList, resultList, response);
    }
    /*-------------------------------装备excel拓展------------------------------*/

    /**
     * 装备清查数据下载模版
     * @param entityName
     * @param fields
     * @param request
     * @param response
     */
    public void equipmentInventoryDataDownloadExcelTemplate(String entityName, Map<String, Integer> fields,
                                                            HttpServletRequest request,
                                                            HttpServletResponse response) {
        // 定义一对一数据源查询条件
        ReferenceDataQuery referenceDataQuery = new ReferenceDataQuery();
        referenceDataQuery.setEntityName("Equip_catalog");
        referenceDataQuery.setSql("classification_type in (2,3) and selectable = 1");
        List<String> values = new ArrayList<>(fields.keySet());
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, values, Arrays.asList(referenceDataQuery));
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        List<Map<String, Object>> afterFilteringFieldList = fieldList.stream()
                .sorted(Comparator.comparingInt(o -> {
                    Object fieldNameObj = o.get(ExcelPersonYXHelper.ENTITY_NAME);
                    String fieldName = fieldNameObj != null ? fieldNameObj.toString() : "";
                    return (int) fields.getOrDefault(fieldName, Integer.MAX_VALUE); // 未定义的字段排在最后
                }))
                .collect(Collectors.toList());
        excelEntityFieldType.put(ExcelPersonYXHelper.FIELD_LIST, afterFilteringFieldList);
        downloadTheTemplate(entityName, excelEntityFieldType, response);


    }

    /**
     * 单位现有资产导出
     * @param entityName
     * @param fields
     * @param request
     * @param response
     */
    public void exportEquipAssets(String entityName, Map<String, Integer> fields,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        // 定义一对一数据源查询条件
        ReferenceDataQuery referenceDataQuery = new ReferenceDataQuery();
        referenceDataQuery.setEntityName("Equip_catalog");
        referenceDataQuery.setSql("classification_type in (2,3) and selectable = 1");
        List<String> values = new ArrayList<>(fields.keySet());
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, values, Arrays.asList(referenceDataQuery));
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        fieldList.remove(2);
        List<Map<String, Object>> afterFilteringFieldList = fieldList.stream()
                .sorted(Comparator.comparingInt(o -> {
                    Object fieldNameObj = o.get(ExcelPersonYXHelper.ENTITY_NAME);
                    String fieldName = fieldNameObj != null ? fieldNameObj.toString() : "";
                    return (int) fields.getOrDefault(fieldName, Integer.MAX_VALUE); // 未定义的字段排在最后
                }))
                .collect(Collectors.toList());
        exportData(entityName, excelEntityFieldType, response);
    }


    /**
     * 被装个人净尺寸导入功能
     * @param entityName
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String,Object>> importPersonalNetSizeExcelRetData(String entityName,Boolean isDirectlyImport, MultipartFile file) {
        List<Map<String,Object>> resultListMap=new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            // 使用 WorkbookFactory 自动识别 .xls 或 .xlsx 格式
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表
            // 获取标题行（第一行）
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IOException("Excel 文件没有标题行");
            }
            Cell cell = headerRow.getCell(headerRow.getLastCellNum()-1);
            String cellValueAsString = ExcelPersonYXHelper.getCellValueAsString(cell);
            //如果是最后一个标题是id主键  修改操作 否则 新增         true修改 false新增
            boolean isSaveOrUpdate= "id主键".equals(cellValueAsString)?true:false;
            int lastColumnIndex = headerRow.getLastCellNum();
            // 遍历数据行（从第二行开始）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                try {
                    Row dataRow = sheet.getRow(i);
                    if (dataRow == null) {
                        continue; // 跳过空行
                    }
                    Map<String, Object> rowMap = new HashMap<>();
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
                    //判断是否 直接添加到数据库
                    if (isDirectlyImport){
                        personalNetSizeSaveImportExcel(entityName, rowMap,workbook,isSaveOrUpdate);
                    }else{
                        //返回数据
                        Map<String, Object> resultMap = saveImportExcelMap(entityName, rowMap, workbook);

                        resultListMap.add(resultMap);
                    }
                }catch (Exception e){
                    String errorMsg =e.getMessage();
                    log.error(errorMsg);
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // 或者记录日志
            throw new RuntimeException("读取 Excel 文件失败", e);
        }
        return resultListMap;
    }
    //特征字段
    private final List<String> featureList=Arrays.asList("挺胸","驼背","溜肩","凸肚","凸臀","端肩","粗短颈");
    //数据添加方法
    public void personalNetSizeSaveImportExcel(String entityName,Map<String,Object> dataMap,Workbook workbook,boolean isSaveOrUpdate) {
        EntityRecord entityRecord = pm.newRecord(entityName);
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Collection<Field> fieldSet = entity.getFieldSet();//取出实体所有字段
        //映射map用来存储字段 对应数据
        for (Map.Entry<String,Object> entry : dataMap.entrySet()) {

            String key = entry.getKey();
            Object value = entry.getValue();
            Optional<Field> first = fieldSet.stream().filter(item -> item.getLabel().equals(key)).findFirst();
            if (first.isPresent()) {
                //如果找到了 创建映射关系
                Field field = first.get();
                FieldType type = field.getType();
                String typeName = type.getName();
                if (ObjectUtil.isNotEmpty(value) && StringUtils.isNotBlank(String.valueOf(value))){
                    Object valueByLabel;
                    //民警人员
                    if ("民警人员".equals(key)){
                        String idCard = String.valueOf(dataMap.get("身份证"));
                        Map<String, Object> map = crudService.queryMapBySql(queryPoliceOfficersByIdCard(idCard));
                        if (!CollectionUtils.isEmpty(map) && ObjectUtils.isEmpty(map.get("clothing_userid"))){
                            continue;
                        }
                        valueByLabel=map.get("clothing_userid");//民警人员id
                        //辅警人员
                    }else if("辅警人员".equals(key)){
                        String idCard = String.valueOf(dataMap.get("身份证"));
                        Map<String, Object> map = crudService.queryMapBySql(queryAuxiliaryPoliceOfficersByIdCard(idCard));
                        if (!CollectionUtils.isEmpty(map) && ObjectUtils.isEmpty(map.get("clothing_auxiliaryid"))){
                            continue;
                        }
                        valueByLabel=map.get("clothing_auxiliaryid");//辅警人员id
                    }else{
                        valueByLabel = ExcelPersonYXHelper.convertDataTypes(value, typeName, key, workbook);
                    }
                    if (!filterFieldType.contains(typeName)){
                        //这里需要判断字段类型 拿出实际值
                        String name = field.getName();
                        entityRecord.setFieldValue(name, valueByLabel);
                    }
                }
            }

        }
        String featureInformation;
        StringJoiner sj = new StringJoiner(",");

        for (String feature : featureList) {
            String featureValue = String.valueOf(dataMap.get(feature));
            if (StringUtils.isNotBlank(featureValue) && featureValue.trim().equals("是")) {
                sj.add(feature);
            }
        }
        featureInformation = sj.length() > 0 ? sj.toString() : null;
        if (StringUtils.isNotBlank(featureInformation)){
            entityRecord.setFieldValue("special_body_type", featureInformation);
        }

        Object fieldValue = entityRecord.getFieldValue(entity.getIdField().getName());
        //添加数据
        if (isSaveOrUpdate && !ObjectUtils.isEmpty(fieldValue)){//修改操作
            crudService.updateRecord(entityRecord);
        }else{//新增操作
            crudService.saveRecord(entityName, null, entityRecord);
            /* super.pm.insert(entityRecord);*/
        }
    }

    /**
     * 通过身份证号查询对应的民警人员
     * @param idCard
     * @return
     */
    private String queryPoliceOfficersByIdCard(String idCard){
        return String.format("select clothing.clothing_userid from t_user_details as details\n" +
                "inner join t_clothing_user as clothing\n" +
                "on details.user_detailsid=clothing.c_user_detail and clothing.isdeleted=0\n" +
                "where details.c_identity_card ='%s' and details.isdeleted=0 limit 1",idCard);
    }

    /**
     * 通过身份号查询对应的辅警人员
     * @param idCard
     * @return
     */
    private String queryAuxiliaryPoliceOfficersByIdCard(String idCard){
        return String.format("select auxiliary.clothing_auxiliaryid from t_user_details as details\n" +
                "inner join t_clothing_auxiliary as auxiliary\n" +
                "on details.user_detailsid=auxiliary.c_user_detail and auxiliary.isdeleted=0\n" +
                "where details.c_identity_card ='%s' and details.isdeleted=0 limit 1",idCard );
    }

    /**
     * 下载体检结果导入模版
     * @param physicalExaminationBatch
     * @param request
     * @param response
     */
    private final String OPTION="单选项";
    private final String TAG="多选项";
    private final String PHYSICAL_EXAMINATION_RESULT_KEY="体检结果ID";
    private final List<String> exclusionHeader=Arrays.asList("批次名称","人员姓名",PHYSICAL_EXAMINATION_RESULT_KEY);
    public void generatePhysicalExaminationTemplate(String physicalExaminationBatch,

                                                    HttpServletRequest request, HttpServletResponse response) {
        //查询该批次下所有的体检结果人员
        List<Map<String, Object>> personnelList = crudService.queryListBySql(queryPersonnelByBatchSql(physicalExaminationBatch));
        //查询该批次下所有的指标
        List<Map<String, Object>> indicatorList = crudService.queryListBySql(queryIndicatorByBatchSql(physicalExaminationBatch));
        //获取下拉数据源
        Map<String, Object> setDataSourceResult = setDataSource(indicatorList);

        List<String> allHeaders = new ArrayList<>(Arrays.asList("批次名称", "人员姓名"));
        Set<String> headers = indicatorList.stream()
                .map(item -> String.valueOf(item.get("c_target_name"))).collect(Collectors.toSet());
        allHeaders.addAll(headers);
        // 4. 生成Excel并导出
        generatePhysicalExaminationExcel(response,personnelList, allHeaders,setDataSourceResult);
    }


    // 生成Excel文件
    private void generatePhysicalExaminationExcel(
            HttpServletResponse response,
            List<Map<String, Object>> data,
            List<String> headers,
            Map<String, Object> setDataSourceResult) {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook()) {
            // 以下为样式
            CellStyle hssfStyle = workbook.createCellStyle();
            hssfStyle.setFillForegroundColor((short) 70);
            hssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            DataFormat dataFormat = workbook.createDataFormat();
            hssfStyle.setDataFormat(dataFormat.getFormat("@"));
            // 居中
            hssfStyle.setAlignment(HorizontalAlignment.CENTER);
            DataFormat format = workbook.createDataFormat();
            // 设置单元格格式为常规
            hssfStyle.setDataFormat(format.getFormat("@"));
            // 设置头格式(第一行|)
            CellStyle columnHeadStyle = workbook.createCellStyle();
            // 居中
            columnHeadStyle.setAlignment(HorizontalAlignment.CENTER);
            SXSSFSheet sheet = workbook.createSheet("体检结果");



            //创建下拉数据源
            createDropDownDataSource(workbook, sheet, setDataSourceResult, headers);
            headers.add(PHYSICAL_EXAMINATION_RESULT_KEY);
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(hssfStyle);
            }






            // 填充数据行
            int rowNum = 1;
            for (Map<String, Object> rowData : data) {
                Row row = sheet.createRow(rowNum++);
                // 填充固定列
                int colNum = 0;
                row.createCell(colNum++).setCellValue((String)rowData.getOrDefault("c_batch_name", ""));
                row.createCell(colNum++).setCellValue((String)rowData.getOrDefault("c_user_name", ""));
                // 填充动态指标列
                for (String header : headers) {
                    if (exclusionHeader.contains(header)) continue;
                    String value = (String)rowData.getOrDefault(header, "");
                    row.createCell(colNum++).setCellValue(value);
                }
                row.createCell(colNum).setCellValue((String) rowData.getOrDefault("health_examination_resultid", ""));
            }

            // 遍历所有列，自动调整列宽以适配标题内容
            for (int i = 0; i < headers.size(); i++) {
                String fieldLabel = headers.get(i);

                // 计算字符数（中英文混合处理）
                int charCount = countChineseChars(fieldLabel) * 2 + (fieldLabel.length() - countChineseChars(fieldLabel)) * 1;

                // 设置列宽（1 字符 ≈ 256 单位）
                int columnWidth = Math.max(20 * 256, charCount * 256); // 最小宽度为 20 字符
                sheet.setColumnWidth(i, columnWidth);
            }
            //隐藏最后一行
            sheet.setColumnHidden(headers.size() - 1, true);
            String fullFileName="体检结果导入模版.xlsx";
            // 设置响应类型
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);

            response.setHeader("Content-Filename", fullFileName);
            workbook.write(response.getOutputStream());

        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }
    //创建下拉数据源
    private void createDropDownDataSource(SXSSFWorkbook workbook, SXSSFSheet sheet, Map<String, Object> setDataSourceResult, List<String> headers){
        //单选数据源
        Map<String, List<Map<String,String>>> optionDataSource = (Map<String, List<Map<String,String>>>)setDataSourceResult.get(OPTION);
        //多选数据源
        List<String> tagDataSource = (List<String>)setDataSourceResult.get(TAG);
        if (!CollectionUtils.isEmpty(tagDataSource)){
            headers.addAll(tagDataSource);
        }
        // 获取下拉框的名称
        List<String> dropDownNameList = new ArrayList<>(optionDataSource.keySet());
        // 循环创建sheet进行生成下拉选择的值
        for (int i = 0; i < dropDownNameList.size(); i++) {
            String dropDownName = dropDownNameList.get(i);
            // 获取值
            List<Map<String,String>> valueList = optionDataSource.get(dropDownName);
            // 获取下拉框的位置
            int index = -1;
            for(int j = 0; j < headers.size(); j++) {
                String header = headers.get(j);
                if(header.equals(dropDownName)) {
                    index = j;
                    break;
                }
            }
            // 设置下拉框
            createDropDownList(workbook,sheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
        }

        for (int i = 0; i < tagDataSource.size(); i++) {
            String dropDownName = tagDataSource.get(i);
            // 获取下拉框的位置
            int index = -1;
            for(int j = 0; j < headers.size(); j++) {
                String header = headers.get(j);
                if(header.equals(dropDownName)) {
                    index = j;
                    break;
                }
            }
            // 设置下拉框
            createDropDownList(workbook,sheet,true,(i+1),dropDownName,tagDowList,1, 10000, index,index);
        }
    }
    /**
     * 处理录入方式
     * @param indicatorList
     * @return
     */
    private Map<String,Object> setDataSource(List<Map<String, Object>> indicatorList){
        Map<String,Object> resultMap = new HashMap<>();
        Map<String, List<Map<String,String>>> optionData =new HashMap<>();//单选项数据源
        List<String> tagDataList = new ArrayList<>();//多选项数据源
        for (Map<String, Object> indicator : indicatorList) {
            //录入方式
            Integer cInputMethod = DataProcessingUtil.parseInteger(indicator.get("c_input_method"));
            //选项
            String cOptionContent = String.valueOf(indicator.get("c_option_content"));
            if (StringUtils.isNotBlank(cOptionContent)){
                String cTargetName = String.valueOf(indicator.get("c_target_name"));
                //只有下拉和多选需要进行处理
                if (cInputMethod==3){//下拉
                    List<String> collect = Arrays.stream(cOptionContent.split("\n")).collect(Collectors.toList());
                    List<Map<String,String>> list=new ArrayList<>();
                    for (String line : collect){
                        Map<String,String> optionMap=new HashMap<>();
                        optionMap.put("label", line);
                        optionMap.put("value", line);
                        list.add(optionMap);
                    }
                    optionData.put(cTargetName,list);
                }else if (cInputMethod==4){//多选
                    List<String> header = Arrays.stream(cOptionContent.split("\n"))
                            .map(item->cTargetName+"_"+item)
                            .collect(Collectors.toList());
                    tagDataList.addAll(header);
                }
            }

        }
        resultMap.put(OPTION, optionData);
        resultMap.put(TAG, tagDataList);
        return resultMap;
    }

    /**
     * 通过体检批次查询所有体检人员
     * @param physicalExaminationBatch
     * @return
     */
    private String queryPersonnelByBatchSql(String physicalExaminationBatch) {
        return String.format("select examination.health_examination_resultid,\n" +
                        "batch.c_batch_name,examination.c_user_name\n" +
                        " from t_health_examination_result as examination\n" +
                        "inner join t_health_examination_batch as batch\n" +
                        "on batch.health_examination_batchid = examination.c_batch_id\n" +
                        "and batch.isdeleted=0\n" +
                        "where examination.isdeleted=0 and examination.c_batch_id='%s' ",
                physicalExaminationBatch);
    }

    /**
     * 通过体检批次查询所有指标
     * @param physicalExaminationBatch
     * @return
     */
    private String queryIndicatorByBatchSql(String physicalExaminationBatch){
        return String.format("select health.c_target_name,health.c_input_method,health.c_option_content from t_health_examination_batch as batch\n" +
                "inner join t_health_ex_batch_target as target\n" +
                "on target.mdhealth_examination_batchid=batch.health_examination_batchid\n" +
                "and target.isdeleted=0\n" +
                "inner join t_health_examination_target as health on\n" +
                "health.health_examination_targetid=target.c_target_id \n" +
                "and health.isdeleted=0\n" +
                "where batch.isdeleted=0 and batch.health_examination_batchid=\n" +
                "'%s'",physicalExaminationBatch);
    }

    /**
     * 通过体检结果id查询对应批次下所有的指标
     * @param physicalExaminationResultsId
     * @return
     */
    private String queryIndicatorByphysicalExaminationResultsIdSql(String physicalExaminationResultsId){
        return String.format("select health.c_target_name,health.c_input_method,health.c_option_content from t_health_examination_batch as batch\n" +
                "inner join t_health_ex_batch_target as target\n" +
                "on target.mdhealth_examination_batchid=batch.health_examination_batchid\n" +
                "and target.isdeleted=0\n" +
                "inner join t_health_examination_target as health on\n" +
                "health.health_examination_targetid=target.c_target_id \n" +
                "and health.isdeleted=0\n" +
                "where batch.isdeleted=0 and batch.health_examination_batchid=\n" +
                " (\n" +
                "select \tc_batch_id\tfrom t_health_examination_result \n" +
                "where isdeleted= 0 and health_examination_resultid='%s');",physicalExaminationResultsId);
    }

    private void createDropDownList(SXSSFWorkbook workbook, SXSSFSheet sheet,
                                    Boolean sheetHidden, int sheetIx, String dropDownName,
                                    List<Map<String, String>> pullDownValue,
                                    int firstRow, int lastRow, int firstCol, int lastCol) {

        // 生成唯一 sheet 名
        String sheetName = dropDownName + "下拉数据源_" + UUID.randomUUID().toString().substring(0, 8);
        SXSSFSheet dropDownSheet = workbook.createSheet(sheetName);

        // 是否隐藏 sheet
        int sheetIndex = workbook.getSheetIndex(sheetName);
        if (sheetIndex != -1) {
            workbook.setSheetHidden(sheetIndex, sheetHidden);
        }

        // 写入下拉数据
        int rowNO = 0;
        SXSSFRow row = dropDownSheet.createRow(rowNO++);
        row.setHeight((short) 400);
        row.createCell(0).setCellValue("label");
        row.createCell(1).setCellValue("value");

        for (Map<String, String> value : pullDownValue) {
            SXSSFRow rowValue = dropDownSheet.createRow(rowNO++);
            rowValue.setHeight((short) 400);
            rowValue.createCell(0).setCellValue(value.get("label"));
            rowValue.createCell(1).setCellValue(value.get("value"));
        }

        // 创建命名区域
        Name categoryName = workbook.createName();
        String uniqueName = "Dropdown_" + UUID.randomUUID().toString().replaceAll("-", "_");
        categoryName.setNameName(uniqueName);

        // 设置引用公式
        int lastDataRow = pullDownValue.size() + 1; // 数据从第2行开始
        categoryName.setRefersToFormula(sheetName + "!$A$2:$A$" + lastDataRow);

        // 创建数据验证
        DataValidationHelper helper = sheet.getDataValidationHelper();
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, firstCol, lastCol);
        DataValidationConstraint constraint = helper.createFormulaListConstraint(uniqueName);
        DataValidation dataValidation = helper.createValidation(constraint, addressList);

        // 兼容性处理
        if (dataValidation instanceof XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true);
            dataValidation.setShowErrorBox(false);
        } else {
            dataValidation.setSuppressDropDownArrow(false);
        }

        sheet.addValidationData(dataValidation);
    }

    /**
     * 体检结果导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String,Object>> importPhysicalExaminationResults(Boolean isDirectlyImport, MultipartFile file){
        List<Map<String,Object>> resultListMap=new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            // 使用 WorkbookFactory 自动识别 .xls 或 .xlsx 格式
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表
            // 获取标题行（第一行）
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IOException("Excel 文件没有标题行");
            }
            List<Map<String, Object>> data=new ArrayList<>();
            int lastColumnIndex = headerRow.getLastCellNum();
            // 遍历数据行（从第二行开始）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                try {
                    Row dataRow = sheet.getRow(i);
                    if (dataRow == null) {
                        continue; // 跳过空行
                    }
                    Map<String, Object> rowMap = new HashMap<>();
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
                    data.add(rowMap);
                }catch (Exception e){
                    String errorMsg =e.getMessage();
                    log.error(errorMsg);
                    e.printStackTrace();
                }
            }
            //判断是否 直接添加到数据库
            if (isDirectlyImport){
                physicalExaminationResultsUpdateImportExcel(data,workbook);
            }
        } catch (IOException e) {
            e.printStackTrace(); // 或者记录日志
            throw new RuntimeException("读取 Excel 文件失败", e);
        }
        return resultListMap;
    }

    private void physicalExaminationResultsUpdateImportExcel(List<Map<String, Object>> data, Workbook workbook) {
        if (CollectionUtils.isEmpty(data)) return;
        String resultId = String.valueOf(data.get(0).get(PHYSICAL_EXAMINATION_RESULT_KEY));
        //通过体检结果id查询对应批次下所有的指标
        List<Map<String, Object>> indicatorListMap = crudService.queryListBySql(queryIndicatorByphysicalExaminationResultsIdSql(resultId));
        //拿出所有的体检结果ID
        String physicalExaminationResultsIds = data.stream().map(
                        item -> "'" + item.get(PHYSICAL_EXAMINATION_RESULT_KEY) + "'")
                .collect(Collectors.joining(","));
        //查询体检明细表
        String filter=String.format("mdHealth_examination_resultId in (%s)", physicalExaminationResultsIds);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Health_examination_result_info", filter, null, null, null, null);
        for (EntityRecord entityRecord : entityRecords) {
            try {
                //指标名称
                String targetName = entityRecord.getFieldValue("target_name");
                //体检结果ID
                ID mdHealthExaminationResultId = entityRecord.getFieldValue("mdHealth_examination_resultId");
                Object theProcessedResult = filteringResult(targetName, mdHealthExaminationResultId, data, indicatorListMap);
                if (ObjectUtils.isEmpty(theProcessedResult)) continue;
                entityRecord.setFieldValue("target_data", theProcessedResult.toString());
                crudService.update(entityRecord);
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
    private Object filteringResult(String targetName,ID mdHealthExaminationResultId,
                                   List<Map<String, Object>> data,List<Map<String, Object>> indicatorListMap){
        Optional<Map<String, Object>> first = data.stream().filter(item ->
                item.get(PHYSICAL_EXAMINATION_RESULT_KEY).equals(mdHealthExaminationResultId.getId())
        ).findFirst();
        if (first.isPresent()) {
            //excel数据
            Map<String, Object> excelDataMap = first.get();

            //查找当前指标的选项类型和值
            Optional<Map<String, Object>> cTargetName = indicatorListMap.stream()
                    .filter(item -> String.valueOf(item.get("c_target_name")).equals(targetName)).
                    findFirst();
            if (cTargetName.isPresent()) {
                Map<String, Object> map = cTargetName.get();
                //选项类型
                Integer cInputMethod = DataProcessingUtil.parseInteger(map.get("c_input_method"));
                //选项值
                String cOptionContent =String.valueOf(map.get("c_option_content"));
                if (cInputMethod==3){//下拉
                    //判断数据格式是否正确
                    List<String> headers = Arrays.stream(cOptionContent.split("\n"))
                            .collect(Collectors.toList());
                    String resultValue = String.valueOf(excelDataMap.get(targetName));
                    if (headers.contains(resultValue)){
                        return resultValue;
                    }
                }else if(cInputMethod==4){//多选
                    List<String> headers = Arrays.stream(cOptionContent.split("\n"))
                            .collect(Collectors.toList());
                    StringJoiner resultValue = new StringJoiner(",");
                    for (String header:headers){
                        String o = String.valueOf(excelDataMap.get(targetName+"_"+header));
                        if ("是".equals(o)){
                            resultValue.add(header) ;
                        }
                    }
                    return resultValue.toString();
                }
                return excelDataMap.get(targetName);
            }
        }
        return null;


    }


    // 日期格式化器
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat ALTERNATE_DATETIME_FORMAT = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
    private static final SimpleDateFormat ALTERNATE_DATE_FORMAT = new SimpleDateFormat("yyyy/MM/dd");
    public List<Map<String, Object>> importExcelRefuelData(
            String entityName, Boolean isDirectlyImport, MultipartFile file) throws Exception {

        // 1. 解析Excel文件
        List<Map<String, Object>> excelData = parseExcelFile(file);

        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }

        // 2. 如果需要直接导入数据库
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveToDatabase(entityName, excelData);
        }

        // 3. 构建返回结果
        return buildResultData(excelData, isDirectlyImport);
    }

    /**
     * 解析Excel文件内容
     */
    public List<Map<String, Object>> parseExcelFile(MultipartFile file) throws IOException {
        List<Map<String, Object>> result = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return result;
            }

            // 获取表头行（第一行）
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new RuntimeException("Excel文件没有表头行");
            }

            int lastRowNum = sheet.getLastRowNum();
            int lastCellNum = headerRow.getLastCellNum();

            // 遍历数据行
            for (int rowNum = 1; rowNum <= lastRowNum; rowNum++) {
                Row dataRow = sheet.getRow(rowNum);
                if (dataRow == null) {
                    continue;
                }

                Map<String, Object> rowData = new HashMap<>();
                boolean isEmptyRow = true;

                // 遍历单元格
                for (int cellNum = 0; cellNum < lastCellNum; cellNum++) {
                    Cell headerCell = headerRow.getCell(cellNum);
                    Cell dataCell = dataRow.getCell(cellNum);

                    String header = getCellStringValue(headerCell);
                    String value = getCellStringValue(dataCell);

                    if (StringUtils.isNotBlank(header)) {
                        rowData.put(header, value);
                    }

                    if (StringUtils.isNotBlank(value)) {
                        isEmptyRow = false;
                    }
                }
                // 跳过空行
                if (!isEmptyRow) {
                    result.add(rowData);
                }
            }
        }

        return result;
    }

    /**
     * 将数据保存到数据库
     */
    public void saveToDatabase(String entityName, List<Map<String, Object>> dataList) {
        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" vehicle_refuel_recordId= '%s' and is_deleted = 0", idFieldName, idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }

    /**
     * 设置记录的字段值
     */
    private void setRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String stations=(String) dataMap.get("站点");
        String stationvalue=null;
        if (stations != null && !stations.trim().isEmpty()) {
            stationvalue = queryStation(stations);
        }
        String carnumber = (String) dataMap.get("车辆信息");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }
        String driverName = (String) dataMap.get("加油司机");
        String driverId = null;
        if (driverName != null && !driverName.trim().isEmpty()) {
            driverId = queryDriverIdByName(driverName);
        }
        // 2. 通过派车申请编号查询派车ID（新增逻辑）
        String dispatchNo = (String) dataMap.get("派车申请");
        String vehicleDispatchId = null;
        if (dispatchNo != null && !dispatchNo.trim().isEmpty()) {
            vehicleDispatchId = queryDispatch(dispatchNo);
        }
        String gasStationBrandText = (String) dataMap.get("加油站品牌");
        String gasStationBrandValue = null;

        // 从下拉选项中获取对应的编码值
        if (gasStationBrandText != null && !gasStationBrandText.trim().isEmpty()) {
            String sql="select entityname,fieldname,value,\"label\" from t_option_item \n" +
                    "where fieldname='gas_station_brand'";
            List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
            for (Map<String, Object> map : mapList) {
                String label = String.valueOf(map.get("label"));
                String value = String.valueOf(map.get("value"));
                if (gasStationBrandText.equals(label)) {
                    gasStationBrandValue = value;
                    break;
                }
            }
            // 如果未找到匹配的选项，可根据业务需求处理（抛异常或使用默认值）
            if (gasStationBrandValue == null) {
                throw new IllegalArgumentException("无效的加油站品牌: " + gasStationBrandText + "，请从下拉选项中选择");
            }
        }
        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();

            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }
            if ("driver_id".equals(fieldName)) {
                if (driverId != null) {
                    record.setFieldValue(fieldName, driverId);
                }
                continue; // 继续处理下一个字段
            }
            if ("vehicle_dispatch_id".equals(fieldName)) {
                if (driverId != null) {
                    record.setFieldValue(fieldName, vehicleDispatchId);
                }
                continue; // 继续处理下一个字段
            }
            if ("station".equals(fieldName)) {
                if (stationvalue != null) {
                    record.setFieldValue(fieldName, stationvalue);
                }
                continue; // 继续处理下一个字段
            }
            // 3. 新增：处理加油站品牌字段（关键修复）
            if ("gas_station_brand".equals(fieldName)) {
                if (gasStationBrandValue != null) {
                    record.setFieldValue(fieldName, gasStationBrandValue);
                }
                continue; // 跳过后续的通用转换逻辑
            }
            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }

    /**
     * 根据字段类型转换值
     */
    private Object convertValueByType(String value, String fieldType) {
        if (value == null || value.trim().isEmpty()) {
            return null; // 空值直接返回null
        }
        String trimmedValue = value.trim(); // 去除首尾空格

        try {
            // 统一转为小写，避免大小写敏感问题
            String lowerFieldType = fieldType.toLowerCase();
            switch (lowerFieldType) {
                // 纯日期类型（仅年月日）
                case "date":
                    try {
                        Date date = DATE_FORMAT.parse(trimmedValue); // 优先yyyy-MM-dd
                        return addCurrentTime(date); // 使用当前时间补充
                    } catch (ParseException e) {
                        Date date = ALTERNATE_DATE_FORMAT.parse(trimmedValue); // 兼容yyyy/MM/dd
                        return addCurrentTime(date); // 使用当前时间补充
                    }

                    // 日期时间类型（年月日时分秒）
                case "datetime":
                case "timestamp":
                    try {
                        // 优先尝试标准格式yyyy-MM-dd HH:mm:ss
                        return DATETIME_FORMAT.parse(trimmedValue);
                    } catch (ParseException e1) {
                        try {
                            // 兼容yyyy/MM/dd HH:mm:ss
                            return ALTERNATE_DATETIME_FORMAT.parse(trimmedValue);
                        } catch (ParseException e2) {
                            try {
                                // 纯日期格式yyyy-MM-dd，自动补充当前时间
                                Date date = DATE_FORMAT.parse(trimmedValue);
                                return addCurrentTime(date);
                            } catch (ParseException e3) {
                                // 纯日期格式yyyy/MM/dd，自动补充当前时间
                                Date date = ALTERNATE_DATE_FORMAT.parse(trimmedValue);
                                return addCurrentTime(date);
                            }
                        }
                    }

                    // 大数字类型（支持高精度小数）
                case "decimal":
                case "bigdecimal":
                case "money":
                    Object inputValue = value;
                    // 如果已经是BigDecimal，直接返回
                    if (inputValue instanceof BigDecimal) {
                        return (BigDecimal) inputValue;
                    }

                    // 如果是数字类型（Integer、Double等），直接转换
                    if (inputValue instanceof Number) {
                        return new BigDecimal(((Number) inputValue).toString());
                    }

                    // 如果是字符串，按原有逻辑处理（补充千分位、百分比等）
                    if (inputValue instanceof String) {
                        String strValue = (String) inputValue;
                        String numericValue = strValue.replaceAll(",", ""); // 处理千分位逗号

                        if (numericValue.isEmpty()) {
                            throw new NumberFormatException("值为空，无法转换为BigDecimal");
                        }

                        // 处理百分比
                        if (numericValue.endsWith("%")) {
                            numericValue = numericValue.replace("%", "");
                            try {
                                return new BigDecimal(numericValue).divide(new BigDecimal(100));
                            } catch (ArithmeticException | NumberFormatException e) {
                                throw new NumberFormatException("无效的百分比格式: " + strValue + ", 错误: " + e.getMessage());
                            }
                        }

                        // 普通数字转换
                        try {
                            return new BigDecimal(numericValue);
                        } catch (NumberFormatException e) {
                            throw new NumberFormatException("无效的数字格式: " + strValue + ", 错误: " + e.getMessage());
                        }
                    }

                    // 其他类型（如Boolean等）无法转换
                    throw new RuntimeException("不支持的类型转换为BigDecimal: " + inputValue.getClass().getName());
                    // 整数类型
                case "integer":
                case "int":
                    return Integer.parseInt(trimmedValue);

                // 长整数类型
                case "long":
                    return Long.parseLong(trimmedValue);

                // 浮点数类型
                case "double":
                    return Double.parseDouble(trimmedValue);
                case "float":
                    return Float.parseFloat(trimmedValue);

                // 布尔类型（支持"是/否"、"true/false"、"1/0"）
                case "boolean":
                    return isBooleanTrue(trimmedValue);

                // 字符串类型（直接返回原值）
                case "string":
                    return trimmedValue;

                // 未匹配的类型（默认按字符串处理）
                default:
                    return trimmedValue;
            }
        } catch (ParseException e) {
            // 日期格式错误统一处理
            throw new RuntimeException(
                    String.format("日期格式错误，值: %s，支持格式: yyyy-MM-dd、yyyy/MM/dd、yyyy-MM-dd HH:mm:ss、yyyy/MM/dd HH:mm:ss",
                            trimmedValue)
            );
        } catch (NumberFormatException e) {
            // 数字格式错误统一处理
            throw new RuntimeException(
                    String.format("数字格式错误，值: %s，目标类型: %s",
                            trimmedValue, fieldType)
            );
        } catch (Exception e) {
            // 其他未知错误
            throw new RuntimeException(
                    String.format("数据转换失败，值: %s，目标类型: %s，错误: %s",
                            trimmedValue, fieldType, e.getMessage())
            );
        }
    }

    /**
     * 为纯日期补充当前时间
     */
    private Date addCurrentTime(Date date) {
        Calendar dateCalendar = Calendar.getInstance();
        dateCalendar.setTime(date);

        // 获取当前时间
        Calendar currentTime = Calendar.getInstance();

        // 保留日期部分，替换为当前时间
        dateCalendar.set(Calendar.HOUR_OF_DAY, currentTime.get(Calendar.HOUR_OF_DAY));
        dateCalendar.set(Calendar.MINUTE, currentTime.get(Calendar.MINUTE));
        dateCalendar.set(Calendar.SECOND, currentTime.get(Calendar.SECOND));
        dateCalendar.set(Calendar.MILLISECOND, currentTime.get(Calendar.MILLISECOND));

        return dateCalendar.getTime();
    }

    /**
     * 判断布尔值（支持多种常见表示方式）
     */
    private boolean isBooleanTrue(String value) {
        String lowerValue = value.toLowerCase();
        return "true".equals(lowerValue)
                || "是".equals(lowerValue)
                || "1".equals(lowerValue)
                || "yes".equals(lowerValue);
    }
    /**
     * 构建返回结果
     */
    private List<Map<String, Object>> buildResultData(List<Map<String, Object>> data, boolean isSaved) {
        return data.stream().map(row -> {
            Map<String, Object> result = new HashMap<>();
            result.put("data", row);
            result.put("status", isSaved ? "已保存" : "未保存");
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 获取单元格的字符串值
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return DATE_FORMAT.format(cell.getDateCellValue());
                } else {
                    // 处理数字，避免科学计数法
                    return new java.math.BigDecimal(cell.getNumericCellValue()).toPlainString();
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    /**
     * 从司机表查询ID
     */
    public String queryDriverIdByName(String driverName) {
        // 假设司机信息表名为driver，字段为driver_id和driver_name
        String filter=String.format(" driver_name='%s' ",driverName);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_driver", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicle_driverId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }
    /**
     * 从派车申请查询ID
     */
    public String queryDispatch(String dispatchno) {
        String filter=String.format(" dispath_no='%s' ",dispatchno);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_dispatch_form", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicle_dispatch_formId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }
    /**
     * 从车辆信息查询ID
     */
    public String queryVehicle(String carnumber) {
        String filter=String.format(" car_number='%s' ",carnumber);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicleId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }

    public String queryunit(String unitid) {
        String filter=String.format(" departmentId='%s' ",unitid);
        List<EntityRecord> records = crudService.queryListRecord("Department", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("departmentId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }

    /**
     * 车辆维修单导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String, Object>> importRepair(String entityName,Boolean isDirectlyImport, MultipartFile file) throws IOException {
        List<Map<String, Object>> excelData = parseExcelFile(file);
        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveRepairToDatabase(entityName,excelData);
        }
        return buildResultData(excelData,isDirectlyImport);
    }


    public void saveRepairToDatabase(String entityName, List<Map<String, Object>> dataList) {

        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingRepairRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setRepairRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingRepairRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" vehicle_maintenance_recordsId= '%s' and is_deleted = 0",idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }
    /**
     * 设置记录的字段值
     */
    private void setRepairRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String carnumber = (String) dataMap.get("车辆信息");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }


        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();

            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }

            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }
    /**
     * 从站点表查询ID
     */
    public String queryStation(String stations) {
        String filter=String.format(" station_name='%s' ",stations);
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_station", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("vehicle_stationId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }


    /**
     * 车辆充电单导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String,Object>> importCharing(String entityName,Boolean isDirectlyImport, MultipartFile file) throws IOException {
        List<Map<String, Object>> excelData = parseExcelFile(file);
        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveCharingToDatabase(entityName,excelData);
        }
        return buildResultData(excelData,isDirectlyImport);
    }
    public void saveCharingToDatabase(String entityName, List<Map<String, Object>> dataList) {

        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingCharingRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setCharingRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingCharingRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" vehicle_other_recordId= '%s' and is_deleted = 0", idFieldName, idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }
    /**
     * 设置记录的字段值
     */
    private void setCharingRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String carnumber = (String) dataMap.get("车辆信息");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }
        // 2. 通过派车申请编号查询派车ID（新增逻辑）
        String dispatchNo = (String) dataMap.get("派车申请");
        String vehicleDispatchId = null;
        if (dispatchNo != null && !dispatchNo.trim().isEmpty()) {
            vehicleDispatchId = queryDispatch(dispatchNo);
        }
        String stations=(String) dataMap.get("站点");
        String stationvalue=null;
        if (stations != null && !stations.trim().isEmpty()) {
            stationvalue = queryStation(stations);
        }

        String gasStationBrandText = (String) dataMap.get("记录类型");
        String gasStationBrandValue = null;

        // 从下拉选项中获取对应的编码值
        if (gasStationBrandText != null && !gasStationBrandText.trim().isEmpty()) {
            String sql="select entityname,fieldname,value,\"label\" from t_option_item \n" +
                    "where entityname='Vehicle_other_record'";
            List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
            for (Map<String, Object> map : mapList) {
                String label = String.valueOf(map.get("label"));
                String value = String.valueOf(map.get("value"));
                if (gasStationBrandText.equals(label)) {
                    gasStationBrandValue = value;
                    break;
                }
            }
            // 如果未找到匹配的选项，可根据业务需求处理（抛异常或使用默认值）
            if (gasStationBrandValue == null) {
                throw new IllegalArgumentException("无效的类型: " + gasStationBrandText + "，请从下拉选项中选择");
            }
        }
        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();
            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }
            if ("vehicle_dispatch".equals(fieldName)) {
                if (vehicleDispatchId != null) {
                    record.setFieldValue(fieldName, vehicleDispatchId);
                }
                continue; // 继续处理下一个字段
            }
            if ("record_type".equals(fieldName)) {
                if (gasStationBrandValue != null) {
                    record.setFieldValue(fieldName, gasStationBrandValue);
                }
                continue; // 跳过后续的通用转换逻辑
            }
            if ("station".equals(fieldName)) {
                if (stationvalue != null) {
                    record.setFieldValue(fieldName, stationvalue);
                }
                continue; // 继续处理下一个字段
            }
            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }


    /**
     * 车辆保单导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String, Object>> importGuaratee(String entityName,Boolean isDirectlyImport, MultipartFile file) throws IOException {
        List<Map<String, Object>> excelData = parseExcelFile(file);
        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveGuarateeToDatabase(entityName,excelData);
        }
        return buildResultData(excelData,isDirectlyImport);
    }


    public void saveGuarateeToDatabase(String entityName, List<Map<String, Object>> dataList) {

        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingGuarateeRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setGuarateeRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingGuarateeRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" insurance_policyId= '%s' and is_deleted = 0", idFieldName, idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }
    /**
     * 设置记录的字段值
     */
    private void setGuarateeRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String unitName = (String) dataMap.get("投保单位");
        String unitId = null;
        if (StringUtils.isNotBlank(unitName)) {
            unitId = queryUnit(unitName);
        }
        String carnumber = (String) dataMap.get("车牌号");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }
        String productname = (String) dataMap.get("保险项目");
        if (productname != null) {
            productname = productname.trim();
        }
        String policynumber = (String) dataMap.get("保险单号");
        if (policynumber != null) {
            policynumber = policynumber.trim();
        }
        String priceStr = (String) dataMap.get("投保金额");
        BigDecimal price = null;
        if (priceStr != null && !priceStr.trim().isEmpty()) {
            price = new BigDecimal(priceStr.trim());
        }

        String stationName=(String) dataMap.get("保险机构");
        String stationvalue=null;
        if (stationName != null && !stationName.trim().isEmpty()) {
            stationvalue = queryInsuare(stationName);
        }
        String gasStationBrandText = (String) dataMap.get("保单状态");
        String gasStationBrandValue = null;

        // 从下拉选项中获取对应的编码值
        if (gasStationBrandText != null && !gasStationBrandText.trim().isEmpty()) {
            String sql="select entityname,fieldname,value,\"label\" from t_option_item \n" +
                    "where entityname='Insurance_policy'";
            List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
            for (Map<String, Object> map : mapList) {
                String label = String.valueOf(map.get("label"));
                String value = String.valueOf(map.get("value"));
                if (gasStationBrandText.equals(label)) {
                    gasStationBrandValue = value;
                    break;
                }
            }
            // 如果未找到匹配的选项，可根据业务需求处理（抛异常或使用默认值）
            if (gasStationBrandValue == null) {
                throw new IllegalArgumentException("无效的类型: " + gasStationBrandText + "，请从下拉选项中选择");
            }
        }
        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();
            if ("unit_id".equals(fieldName)) {
                if (unitId != null) {
                    record.setFieldValue(fieldName, unitId);
                }
                continue;
            }
            if ("product_name".equals(fieldName)) {
                if (productname != null) {
                    record.setFieldValue(fieldName, productname);
                }
                continue;
            }
            if ("price".equals(fieldName)) {
                if (price != null) {
                    record.setFieldValue(fieldName, price);
                }
                continue;
            }
            if ("policy_number".equals(fieldName)) {
                if (policynumber != null) {
                    record.setFieldValue(fieldName, policynumber);
                }
                continue;
            }
            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }
            if ("insurance_company".equals(fieldName)) {
                if (stationvalue != null) {
                    record.setFieldValue(fieldName, stationvalue);
                }
                continue; // 继续处理下一个字段
            }
            if ("status".equals(fieldName)) {
                if (gasStationBrandValue != null) {
                    record.setFieldValue(fieldName, gasStationBrandValue);
                }
                continue; // 跳过后续的通用转换逻辑
            }
            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }
    /**
     * 从单位表查询ID
     */
    public String queryUnit(String unitName) {
        String filter=String.format(" unit_name='%s' ",unitName);
        List<EntityRecord> records = crudService.queryListRecord("Unit", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("unitId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }
    /**
     * 从保险公司表查询ID
     */
    public String queryInsuare(String stationName) {
        String filter=String.format(" company_name='%s' ",stationName);
        List<EntityRecord> records = crudService.queryListRecord("Insurance_company", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("insurance_companyId");
            return fieldValue != null ? fieldValue.toString() : null;
        }
        return null;
    }

    /**
     * 车辆过桥费导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String,Object>> importHigh(String entityName,Boolean isDirectlyImport, MultipartFile file) throws IOException {
        List<Map<String, Object>> excelData = parseExcelFile(file);
        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveHighToDatabase(entityName,excelData);
        }
        return buildResultData(excelData,isDirectlyImport);
    }
    public void saveHighToDatabase(String entityName, List<Map<String, Object>> dataList) {

        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingHighRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setHighRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingHighRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" vehicle_other_recordId= '%s' and is_deleted = 0", idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }
    /**
     * 设置记录的字段值
     */
    private void setHighRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String carnumber = (String) dataMap.get("车牌号");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }
        String cardnumber = (String) dataMap.get("畅行卡号");
        if (cardnumber != null) {
            cardnumber = cardnumber.trim();
        }
        String remark = (String) dataMap.get("通行信息");
        if (remark != null) {
            remark = remark.trim();
        }
        String costtr = (String) dataMap.get("应收金额");
        BigDecimal cost = null;
        if (costtr != null && !costtr.trim().isEmpty()) {
            cost = new BigDecimal(costtr.trim());
        }
        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();
            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }
            if ("movefreely_cardnumber".equals(fieldName)) {
                if (cardnumber != null) {
                    record.setFieldValue(fieldName, cardnumber);
                }
                continue; // 继续处理下一个字段
            }
            if ("cost".equals(fieldName)) {
                if (cost != null) {
                    record.setFieldValue(fieldName, cost);
                }
                continue; // 继续处理下一个字段
            }
            if ("remark".equals(fieldName)) {
                if (remark != null) {
                    record.setFieldValue(fieldName, remark);
                }
                continue; // 继续处理下一个字段
            }
            if ("record_type".equals(fieldName)) { // 假设字段名为record_type
                record.setFieldValue(fieldName, 1);
                continue;
            }

            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }

    /**
     * 车辆违章费导入功能
     * @param isDirectlyImport
     * @param file
     * @return
     */
    public List<Map<String,Object>> importregulation(String entityName,Boolean isDirectlyImport, MultipartFile file) throws IOException {
        List<Map<String, Object>> excelData = parseExcelFile(file);
        if (CollectionUtils.isEmpty(excelData)) {
            throw new RuntimeException("Excel文件中没有有效数据");
        }
        if (Boolean.TRUE.equals(isDirectlyImport)) {
            saveRegulationToDatabase(entityName,excelData);
        }
        return buildResultData(excelData,isDirectlyImport);
    }
    public void saveRegulationToDatabase(String entityName, List<Map<String, Object>> dataList) {

        // 获取实体元数据
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        if (entity == null) {
            throw new RuntimeException("实体不存在: " + entityName);
        }
        Collection<Field> fields = entity.getFieldSet();
        String idFieldName = entity.getIdField().getName();

        // 处理每一行数据
        for (Map<String, Object> dataMap : dataList) {
            try {
                // 判断是新增还是更新
                Object idValue = dataMap.get(idFieldName);
                boolean isUpdate = idValue != null && StringUtils.isNotBlank(idValue.toString());

                // 获取或创建实体记录
                EntityRecord record = isUpdate ?
                        getExistingRegulationRecord(entityName, idFieldName, idValue.toString()) :
                        pm.newRecord(entityName);

                if (isUpdate && record == null) {
                    throw new RuntimeException("未找到ID为" + idValue + "的记录，无法更新");
                }

                // 设置字段值
                setRegulationRecordFieldValues(record, fields, dataMap);

                // 保存记录
                if (isUpdate) {
                    crudService.updateRecord(record);
                } else {
                    crudService.saveRecord(entityName, null, record);
                }
            } catch (Exception e) {
                throw new RuntimeException("处理数据失败: " + e.getMessage() + "，数据: " + dataMap, e);
            }
        }
    }

    /**
     * 获取已存在的记录
     */
    private EntityRecord getExistingRegulationRecord(String entityName, String idFieldName, String idValue) {
        String filter = String.format(" vehicle_other_recordId= '%s' and is_deleted = 0", idValue);
        List<EntityRecord> records = crudService.queryListRecord(idFieldName, filter,
                null, null, null, null);
        return CollectionUtils.isEmpty(records) ? null : records.get(0);
    }
    /**
     * 设置记录的字段值
     */
    private void setRegulationRecordFieldValues(EntityRecord record, Collection<Field> fields, Map<String, Object> dataMap) {
        String carnumber = (String) dataMap.get("号牌号码");
        String vehicleId = null;
        if (carnumber != null && !carnumber.trim().isEmpty()) {
            vehicleId = queryVehicle(carnumber);
        }
        String gasStationBrandValue = "5";
        String type = (String) dataMap.get("号牌种类");
        if (type != null) {
            type = type.trim();
        }
        String lawunit = (String) dataMap.get("违法采集机关");
        if (lawunit != null) {
            lawunit = lawunit.trim();
        }
        String remark = (String) dataMap.get("违法行为");
        if (remark != null) {
            remark = remark.trim();
        }
        String opertimeStr = (String) dataMap.get("违法时间");
        LocalDateTime opertime = null;
        if (opertimeStr != null && !opertimeStr.trim().isEmpty()) {
            opertimeStr = opertimeStr.trim();
            String[] patterns = {
                    "yyyy/MM/dd HH:mm:ss",
                    "yyyy-MM-dd HH:mm:ss",
                    "yyyy/MM/dd",
                    "yyyy-MM-dd"
            };

            for (String pattern : patterns) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                    if (pattern.contains("HH")) {
                        // 解析包含时间的格式
                        opertime = LocalDateTime.parse(opertimeStr, formatter);
                    } else {
                        // 解析纯日期格式，补充默认时间（00:00:00）
                        LocalDate date = LocalDate.parse(opertimeStr, formatter);
                        opertime = date.atStartOfDay();
                    }
                    break; // 解析成功则退出循环
                } catch (DateTimeParseException e) {
                    continue;
                }
            }

        }
        String departmentid = (String) dataMap.get("机动车所有人");
        String ownerDepartment=null;
        if (departmentid != null) {
            ownerDepartment=queryunit(departmentid);
        }

        for (Field field : fields) {
            // 字段标签（对应Excel表头）
            String fieldLabel = field.getLabel();
            // 字段名称（数据库字段名）
            String fieldName = field.getName();
            // 字段类型
            String fieldType = field.getType().getName().toLowerCase();
            if ("vehicle_id".equals(fieldName)) {
                if (vehicleId != null) {
                    record.setFieldValue(fieldName, vehicleId);
                }
                continue; // 继续处理下一个字段
            }
            if ("law_unit".equals(fieldName)) {
                if (lawunit != null) {
                    record.setFieldValue(fieldName, lawunit);
                }
                continue; // 继续处理下一个字段
            }
            if ("operator_time".equals(fieldName)) {
                if (opertime != null) {

                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    record.setFieldValue(fieldName, opertime.format(outputFormatter));
                }
                continue; // 继续处理下一个字段
            }
            if ("remark".equals(fieldName)) {
                if (remark != null) {
                    record.setFieldValue(fieldName, remark);
                }
                continue; // 继续处理下一个字段
            }
            if ("ownerDepartment".equals(fieldName)) {
                if (ownerDepartment != null) {
                    record.setFieldValue(fieldName, ownerDepartment);
                }
                continue; // 继续处理下一个字段
            }
            if ("carnumber_type".equals(fieldName)) {
                if (type != null) {
                    record.setFieldValue(fieldName, type);
                }
                continue; // 继续处理下一个字段
            }
            if ("record_type".equals(fieldName)) {
                record.setFieldValue(fieldName, gasStationBrandValue);
                continue;
            }
            // 从数据中获取对应的值
            Object value = dataMap.get(fieldLabel);
            if (value == null) {
                continue;
            }

            String valueStr = value.toString().trim();
            if (valueStr.isEmpty()) {
                continue;
            }

            // 转换值为正确的类型
            Object convertedValue = convertValueByType(valueStr, fieldType);
            if (convertedValue != null) {
                record.setFieldValue(fieldName, convertedValue);
            }
        }
    }
    //供应商风险监控表
    List<String> procSupplierRiskMonitorField=Arrays.asList("supplier_id","risk_id","risk_type","severity","risk_desc","is_resolved","occur_date");
    //采购供应商资质信息
    List<String> procSupplierCerificateField=Arrays.asList("supplier_id","cert_id","cert_no","cert_type","scan_file","expire_date","issue_date");
    //业务评估表
    List<String> procSupplierPerfEvalField=Arrays.asList("supplier_id","proc_project_id","complaint_count","quality_pass_rate","delivery_rate","eval_date");


    // 导出采购供应商的相关数据
    public void exportTheRelevantDataOfThePurchasingSuppliers(String supplierId, HttpServletResponse response) throws IOException {
        String filter = String.format("supplier_id = '%s'", supplierId);
        // 查询各类数据
        //供应商风险监控数据
        QuerySchema querySchemaMo = new QuerySchema();
        querySchemaMo.setFilter(filter);
        querySchemaMo.setMainEntity("Proc_supplier_risk_monitor");
        querySchemaMo.setSelectFields(procSupplierRiskMonitorField.stream().collect(Collectors.joining(",")));
        List<Map<String, Object>> riskMonitorRecords = crudService.queryListMap(querySchemaMo, null);
        //业务评估数据
        QuerySchema querySchemaEv = new QuerySchema();
        querySchemaEv.setFilter(filter);
        querySchemaEv.setMainEntity("Proc_Supplier_Perf_Eval");
        querySchemaEv.setSelectFields(procSupplierPerfEvalField.stream().collect(Collectors.joining(",")));
        List<Map<String, Object>> perfEvalRecords = crudService.queryListMap(querySchemaEv, null);
        //供应商资质信息
        QuerySchema querySchemaCe = new QuerySchema();
        querySchemaCe.setFilter(filter);
        querySchemaCe.setMainEntity("Proc_supplier_cerificate");
        querySchemaCe.setSelectFields(procSupplierCerificateField.stream().collect(Collectors.joining(",")));
        List<Map<String, Object>> certificateRecords = crudService.queryListMap(querySchemaCe, null);

        // 创建Excel工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();

        // 调用通用方法创建三个工作表
        String supplierName1 =createSheet("Proc_supplier_risk_monitor",workbook,"供应商风险监控", riskMonitorRecords);
        String supplierName2 =createSheet("Proc_Supplier_Perf_Eval",workbook, "供应商业务评估", perfEvalRecords);
        String supplierName3 =createSheet("Proc_supplier_cerificate",workbook, "供应商资质信息", certificateRecords);

        // 生成文件名
        String fileName = "供应商综合报告";
        String supplierName = StringUtils.isNotBlank(supplierName1) ? supplierName1 :
                (StringUtils.isNotBlank(supplierName2) ? supplierName2 : supplierName3);
        String fullFileName = fileName + "-" + supplierName + ".xlsx";

        // 设置响应类型
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

        String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
        String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
        response.setHeader("Content-Disposition", contentDisposition);
        response.setHeader("Content-Filename", fullFileName);


        // 写入响应流
        try (OutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
            workbook.dispose(); // 清理临时文件
        }
    }

    /**
     * 通用的工作表创建方法
     * @param workbook 工作簿
     * @param sheetName 工作表名称
     * @param records 数据记录列表
     */
    private String createSheet(String entityName,SXSSFWorkbook workbook, String sheetName,List<Map<String, Object>> records) {
        if (CollectionUtils.isEmpty(records)) {
            return null;
        }
        String supplierName=null;
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        List<Field> fieldSet = entity.getFieldSet().stream().collect(Collectors.toList());
        SXSSFSheet sheet = workbook.createSheet(sheetName);
        sheet.trackAllColumnsForAutoSizing();

        // 创建表头和数据样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);

        List<String> fieldNames = new ArrayList<>(records.get(0).keySet());

        // 创建表头行
        int rowNum = 0;
        SXSSFRow headerRow = sheet.createRow(rowNum++);
        List<String> fieldLabels=new ArrayList<>();
        int colIndex = 0; // 实际列索引
        // 设置表头
        String filterFieldName="";
        for (int i = 0; i < fieldNames.size(); i++) {
            int finalI = i;
            Optional<Field> first = fieldSet.stream().filter(item -> item.getName().equals(fieldNames.get(finalI))).findFirst();
            if (first.isPresent()){
                String label = first.get().getLabel();
                if ("id主键".equals(label)){
                    filterFieldName=fieldNames.get(finalI);
                    continue;
                }
                SXSSFCell cell = headerRow.createCell(colIndex);
                fieldLabels.add(label);
                cell.setCellValue(label);
                cell.setCellStyle(headerStyle);
                colIndex++;
            }
        }

        // 填充数据
        for (Map<String,Object> record : records) {
            SXSSFRow dataRow = sheet.createRow(rowNum++);
            colIndex = 0; // 重置列索引
            for (int i = 0; i < fieldNames.size(); i++) {
                String fieldName = fieldNames.get(i);
                if (fieldName.equals(filterFieldName))continue;
                SXSSFCell cell = dataRow.createCell(colIndex);
                Object value = record.get(fieldName);
                String valueToString = ExcelPersonYXHelper.processValue(value, null, null);
                cell.setCellValue(valueToString);
                cell.setCellStyle(dataStyle);
                colIndex++;
                if ("supplier_id".equals(fieldName)){
                    supplierName=valueToString;
                }
            }
        }

        // 遍历所有列，自动调整列宽以适配标题内容
        for (int i = 0; i < fieldLabels.size(); i++) {
            String fieldLabel =fieldLabels.get(i);

            // 计算字符数（中英文混合处理）
            int charCount = countChineseChars(fieldLabel) * 2 + (fieldLabel.length() - countChineseChars(fieldLabel)) * 1;

            // 设置列宽（1 字符 ≈ 256 单位）
            int columnWidth = Math.max(20 * 256, charCount * 256); // 最小宽度为 20 字符
            sheet.setColumnWidth(i, columnWidth);
        }
        return supplierName;
    }

    // 创建表头样式（保持不变）
    private CellStyle createHeaderStyle(SXSSFWorkbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // 添加边框
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        return headerStyle;
    }

    // 创建数据行样式（保持不变）
    private CellStyle createDataStyle(SXSSFWorkbook workbook) {
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.CENTER);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // 添加边框
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        return dataStyle;
    }

    /**
     *
     * @return
     */
    private Map<String,Object> querySalaryDetailsSelectFiled(Entity salaryDetails,List<Map<String, Object>> salaryItemRecords){
        Map<String,Object> fieldMap=new HashMap<>();
        //查询工资项目中定义的字段
        // 先查询工资项目中每个字段的类型
        String filter = String.format("status = %d", 1);
        QuerySchema salaryItemQuerySchema = new QuerySchema();
        salaryItemQuerySchema.setFilter(filter);
        salaryItemQuerySchema.setMainEntity("Salary_item");
        salaryItemQuerySchema.setSelectFields("project_name,withholding_type");
        List<Field> fieldSet = new ArrayList<>(salaryDetails.getFieldSet());
        for (Field field:fieldSet){
            String label = field.getLabel();
            String name = field.getName();
            Optional<Map<String, Object>> first = salaryItemRecords.stream().
                    filter(item -> item.get("project_name").equals(label)).findFirst();
            first.ifPresent(item->{
                Object withholdingType = item.get("withholding_type");
                String fieldType = ExcelPersonYXHelper.processValue(withholdingType, null, null);
                fieldMap.put(name,fieldType);
            });
        }
        return fieldMap;
    }
    /**
     * 工资明细导出功能
     * @param excelExportEntities
     * @param response
     */
    public void exportOfSalaryDetails(ListQueryRequestBody excelExportEntities, HttpServletResponse response) throws IOException {
        String entityName = excelExportEntities.getMainEntity();
        String modelName = excelExportEntities.getModelName();
        // 自定义标题名称
        Map<String, Object> customTitleMap = new HashMap<>();
        QuerySchema querySchema = excelExportEntities.querySchema();
        //查询当前实体所有家字段
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        //查询工资项目
        String filter = String.format("status = %d", 1);
        QuerySchema salaryItemQuerySchema = new QuerySchema();
        salaryItemQuerySchema.setFilter(filter);
        salaryItemQuerySchema.setMainEntity("Salary_item");
        salaryItemQuerySchema.setSelectFields("project_name,withholding_type");
        List<Map<String, Object>> salaryItemRecords = crudService.queryListMap(salaryItemQuerySchema, null);

        Map<String, Object> fieldMap = querySalaryDetailsSelectFiled(entity,salaryItemRecords);
        String selectFields = fieldMap.keySet().stream().collect(Collectors.joining(","));
        String additionFields="employee_id,employee_id.user_details_id.identity_card,employee_id.user_details_id.location_department,distribution_month,actual_amount,";
        String allFields=additionFields+selectFields;
        querySchema.setSelectFields(allFields);
        List<String> fileNameList =new ArrayList<>(Arrays.asList(allFields.split(",")));

        List<Map<String, Object>> resultList = crudService.queryListMap(querySchema, null);
        resultList.forEach(item -> {
            //计算发放小计 和扣发小计
            BigDecimal distributeSmallSum=BigDecimal.ZERO;//发放小计
            BigDecimal deductTheExpenseSum=BigDecimal.ZERO;//扣发小计
            Set<String> fieldNameSet = item.keySet();
            for (String fieldName : fieldNameSet) {
                if(!"employee_id.user_details_id.identity_card".equals(fieldName) && !"employee_id.user_details_id.location_department".equals(fieldName)){
                    Optional<Map<String, Object>> first = salaryItemRecords.stream()
                            .filter(item1 -> item1.get("project_name").equals(entity.getField(fieldName).getLabel())).findFirst();
                    if (first.isPresent()) {
                        Map<String, Object> entityRecord = first.get();
                        Object withholdingType = entityRecord.get("withholding_type");
                        String filedType = ExcelPersonYXHelper.processValue(withholdingType, null, null);
                        if("发放".equals(filedType)){
                            BigDecimal distributeSmall = DataProcessingUtil.toBigDecimal(item.get(fieldName), BigDecimal.ZERO);
                            distributeSmallSum= distributeSmallSum.add(distributeSmall);
                        }else if("扣费".equals(filedType)){
                            BigDecimal deductTheExpense = DataProcessingUtil.toBigDecimal(item.get(fieldName), BigDecimal.ZERO);
                            deductTheExpenseSum=deductTheExpenseSum.add(deductTheExpense);
                        }
                    }
                }

            }
            item.put("distributeSmallSum", distributeSmallSum);//发放
            item.put("deductTheExpenseSum", deductTheExpenseSum);//扣费

        });
        customTitleMap.put("employee_id.user_details_id.identity_card","身份证号");
        customTitleMap.put("employee_id.user_details_id.location_department","处科室");
        salaryDetailsGenerateExcel(salaryItemRecords,customTitleMap, entityName, modelName, fileNameList, resultList, response);


    }
    /**工资明细导出
     *
     * @param salaryItemRecords 工资项目记录
     * @param customTitleName 自定义标题名
     * @param entityName 实体名
     * @param modelName 模型名
     * @param fileNameList 字段名列表
     * @param exportData 导出数据
     * @param response HTTP响应
     * @throws IOException 异常
     */
    public void salaryDetailsGenerateExcel(List<Map<String, Object>> salaryItemRecords, Map<String,Object> customTitleName,
                                           String entityName, String modelName, List<String> fileNameList,
                                           List<Map<String, Object>> exportData, HttpServletResponse response) throws IOException {
        List<Map<String,Object>> allField = new ArrayList<>();
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Field idField = entity.getIdField();
        String idFieldName = idField.getName();
        fileNameList.add(0, idFieldName);

        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel();
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String fullFileName = fileName + "-" + timestamp + ".xlsx";

        // 设置响应类型
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
        String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
        response.setHeader("Content-Disposition", contentDisposition);
        response.setHeader("Content-Filename", fullFileName);

        // 创建Excel工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        SXSSFSheet sheet = workbook.createSheet(fileName);
        sheet.trackAllColumnsForAutoSizing();
        sheet.setDefaultColumnWidth(20);

        // 创建样式
        CellStyle hssfStyle = workbook.createCellStyle();
        hssfStyle.setFillForegroundColor((short) 70);
        hssfStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        DataFormat dataFormat = workbook.createDataFormat();
        hssfStyle.setDataFormat(dataFormat.getFormat("@"));
        hssfStyle.setAlignment(HorizontalAlignment.CENTER);
        hssfStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        hssfStyle.setBorderTop(BorderStyle.THIN);
        hssfStyle.setBorderBottom(BorderStyle.THIN);
        hssfStyle.setBorderLeft(BorderStyle.THIN);
        hssfStyle.setBorderRight(BorderStyle.THIN);

        // 创建类型行样式（第一行）
        CellStyle typeRowStyle = workbook.createCellStyle();
        typeRowStyle.setAlignment(HorizontalAlignment.CENTER);
        typeRowStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        typeRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        typeRowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        typeRowStyle.setBorderTop(BorderStyle.THIN);
        typeRowStyle.setBorderBottom(BorderStyle.THIN);
        typeRowStyle.setBorderLeft(BorderStyle.THIN);
        typeRowStyle.setBorderRight(BorderStyle.THIN);

        // 获取所有字段信息
        Collection<Field> fieldSet1 = entity.getFieldSet();
        List<Map<String,Object>> fieldSet = ExcelPersonYXHelper.getEntityFields(entityName, modelName);
        allField.addAll(fieldSet);

        fieldSet1.stream().forEach(field -> {
            String name = field.getName();
            boolean exists = allField.stream().anyMatch(item -> name.equals(item.get("fieldName")));
            if (!exists) {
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
            }
        });

        // 过滤并排序字段
        List<Map<String, Object>> filterFileNameList = allField.stream()
                .filter(item -> {
                    String fieldName = String.valueOf(item.get("fieldName"));
                    return fileNameList.contains(fieldName);
                }).collect(Collectors.toList());

        // 确定每个字段的类型并分组
        Map<String, List<Integer>> typeColumnMap = new LinkedHashMap<>();
        for (int i = 0; i < filterFileNameList.size(); i++) {
            Map<String, Object> fieldMap = filterFileNameList.get(i);
            String fieldLabel = String.valueOf(fieldMap.get("fieldLabel"));
            String fieldName = String.valueOf(fieldMap.get("fieldName"));

            // 跳过ID字段
            if("salary_detailsId".equals(fieldName)){
                continue;
            }

            // 特殊字段处理
            List<String> specialFields = Arrays.asList("employee_id", "payroll_status", "idCar", "department","actual_amount");
            if (specialFields.contains(fieldName)) {
                if (!typeColumnMap.containsKey(" ")) {
                    typeColumnMap.put(" ", new ArrayList<>());
                }
                typeColumnMap.get(" ").add(i);
                continue;
            }

            // 从工资项目中获取字段类型
            Optional<Map<String, Object>> first = salaryItemRecords.stream()
                    .filter(item -> item.get("project_name").equals(fieldLabel)).findFirst();

            if (first.isPresent()) {
                Map<String, Object> entityRecord = first.get();
                Object withholdingType = entityRecord.get("withholding_type");
                String fieldType = ExcelPersonYXHelper.processValue(withholdingType, null, null);

                if (!typeColumnMap.containsKey(fieldType)) {
                    typeColumnMap.put(fieldType, new ArrayList<>());
                }
                typeColumnMap.get(fieldType).add(i);
            } else {
                if (!typeColumnMap.containsKey(" ")) {
                    typeColumnMap.put(" ", new ArrayList<>());
                }
                typeColumnMap.get(" ").add(i);
            }
        }

        // 排序类型
        typeColumnMap = typeColumnMap.entrySet()
                .stream()
                .sorted((e1, e2) -> {
                    // 定义排序优先级
                    return Integer.compare(getSortOrder(e1.getKey()), getSortOrder(e2.getKey()));
                })
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new // 保持排序后的顺序
                ));

        // 创建类型行（第一行）和标题行（第二行）
        int rowNo = 0;
        Row typeRow = sheet.createRow(rowNo++);
        Row titleRow = sheet.createRow(rowNo++);

        // 重新组织字段列表，为每个类型添加小计字段
        List<Map<String, Object>> finalFieldList = new ArrayList<>();
        List<Integer> originalToNewIndexMap = new ArrayList<>();
        for (int i = 0; i < filterFileNameList.size(); i++) {
            originalToNewIndexMap.add(-1);
        }

        int currentIndex = 0;
        for (Map.Entry<String, List<Integer>> entry : typeColumnMap.entrySet()) {
            String fieldType = entry.getKey();
            List<Integer> indices = entry.getValue();

            // 如果不是空格类型，添加小计字段
            if ("发放".equals(fieldType) || "扣费".equals(fieldType)) {
                Map<String, Object> subtotalField = new HashMap<>();
                String subtotalFieldName = fieldType.equals("发放") ? "distributeSmallSum" :
                        fieldType.equals("扣费") ? "deductTheExpenseSum" : fieldType + "小计";
                String subtotalFieldLabel = fieldType.equals("发放") ? "发放小计" :
                        fieldType.equals("扣费") ? "扣费小计" : fieldType + "小计";

                subtotalField.put("fieldName", subtotalFieldName);
                subtotalField.put("fieldLabel", subtotalFieldLabel);
                subtotalField.put("fieldType", "BigDecimal");
                subtotalField.put("isSubtotal", true);
                finalFieldList.add(subtotalField);
                currentIndex++;
            }

            for (Integer index : indices) {
                finalFieldList.add(filterFileNameList.get(index));
                originalToNewIndexMap.set(index, currentIndex);
                currentIndex++;
            }
        }

        // 设置标题行
        for (int i = 0; i < finalFieldList.size(); i++) {
            Map<String, Object> field = finalFieldList.get(i);
            String fieldLabel = String.valueOf(field.get("fieldLabel"));

            // 判断是否需要自定义标题名称
            if (!CollectionUtils.isEmpty(customTitleName)) {
                for (Map.Entry<String, Object> entry : customTitleName.entrySet()) {
                    String keyFieldName = entry.getKey();
                    String fieldName = String.valueOf(field.get("fieldName"));
                    if (fieldName.equals(keyFieldName)) {
                        fieldLabel = String.valueOf(entry.getValue());
                    }
                }
            }

            Cell titleCell = titleRow.createCell(i);
            titleCell.setCellValue(fieldLabel);
            titleCell.setCellStyle(hssfStyle);
        }

        // 创建类型行的合并单元格
        currentIndex = 0;
        for (Map.Entry<String, List<Integer>> entry : typeColumnMap.entrySet()) {
            String fieldType = entry.getKey();
            List<Integer> indices = entry.getValue();
            int startCol = currentIndex;

            int endCol = currentIndex + indices.size() - 1;

            // 设置类型单元格
            Cell typeCell = typeRow.createCell(startCol);
            typeCell.setCellStyle(typeRowStyle);
            typeCell.setCellValue(fieldType);

            // 对于空格类型，为每个字段单独创建合并单元格
            if (" ".equals(fieldType)) {
                // 对于空格类型，为每个字段单独创建合并单元格
                for (int i = 0; i < indices.size(); i++) {
                    // 合并当前列的第一行和第二行
                    CellRangeAddress mergedRegion = new CellRangeAddress(0, 1, currentIndex, currentIndex);
                    sheet.addMergedRegion(mergedRegion);
                    setBorderStyle(BorderStyle.THIN, mergedRegion, sheet);

                    // 将标题行的值复制到类型行
                    Cell titleCell = titleRow.getCell(currentIndex);
                    String titleValue = titleCell.getStringCellValue();
                    typeCell.setCellValue(titleValue);

                    // 清空标题行的值
                    titleCell.setCellValue("");

                    // 移动到下一列
                    currentIndex++;

                    // 为下一列创建新的类型单元格
                    if (i < indices.size() - 1) {
                        typeCell = typeRow.createCell(currentIndex);
                        typeCell.setCellStyle(typeRowStyle);
                    }
                }
            }
            // 对于其他类型，正常处理
            else {
                int endColWithSubtotal = endCol;

                // 如果不是空格类型，需要加上小计字段
                if ("发放".equals(fieldType) || "扣费".equals(fieldType)) {
                    endColWithSubtotal += 1; // 小计字段占一列
                }

                // 如果该类型有多个字段或包含小计字段，合并单元格
                if (endColWithSubtotal > startCol) {
                    CellRangeAddress mergedRegion = new CellRangeAddress(0, 0, startCol, endColWithSubtotal);
                    sheet.addMergedRegion(mergedRegion);
                    setBorderStyle(BorderStyle.THIN, mergedRegion, sheet);
                }
                currentIndex = endColWithSubtotal + 1;
            }
        }

        // 获取 需要选择字段中的 所有值
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, fileNameList, null);
        // 获取添加完值的字段集合
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();

        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
        }

        // 设置下拉框（从第三行开始）
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName);

                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < finalFieldList.size(); j++) {
                    Map<String, Object> map = finalFieldList.get(j);
                    if(String.valueOf(map.get("fieldLabel")).equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }

                // 设置下拉框
                if (index >= 0) {
                    ExcelPersonYXHelper.createDropDownList(workbook, sheet, true, (i + 1), dropDownName, valueList, 2, 10000, index, index);
                }
            }
        }

        // 填充数据
        for (int i = 0; i < exportData.size(); i++) {
            Row row = sheet.createRow(i + rowNo);
            Map<String, Object> rowData = exportData.get(i);
            for (int j = 0; j < finalFieldList.size(); j++) {
                Map<String,Object> field = finalFieldList.get(j);
                String fieldName = String.valueOf(field.get("fieldName"));
                Object value;

                // 如果是小计字段，从rowData中获取计算好的值
                if (field.containsKey("isSubtotal") && (Boolean) field.get("isSubtotal")) {
                    if ("distributeSmallSum".equals(fieldName)) {
                        value = rowData.get("distributeSmallSum");
                    } else if ("deductTheExpenseSum".equals(fieldName)) {
                        value = rowData.get("deductTheExpenseSum");
                    } else {
                        value = "";
                    }
                } else {
                    value = rowData.get(fieldName);
                }

                Cell cell = row.createCell(j);

                // 填入数据
                cell.setCellValue(ExcelPersonYXHelper.processValue(value, null, null));

                // 样式
                CellStyle dataCellStyle = workbook.createCellStyle();
                dataCellStyle.setAlignment(HorizontalAlignment.CENTER);
                dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
                cell.setCellStyle(dataCellStyle);
            }
        }

        // 遍历所有列，自动调整列宽以适配标题内容
        for (int i = 0; i < finalFieldList.size(); i++) {
            String fieldLabel = (String) finalFieldList.get(i).get("fieldLabel");

            // 计算字符数（中英文混合处理）
            int charCount = countChineseChars(fieldLabel) * 2 + (fieldLabel.length() - countChineseChars(fieldLabel)) * 1;

            // 设置列宽（1 字符 ≈ 256 单位）
            int columnWidth = Math.max(20 * 256, charCount * 256);
            sheet.setColumnWidth(i, columnWidth);
        }

        workbook.write(response.getOutputStream());
        workbook.dispose();
        workbook.close();
    }

}
