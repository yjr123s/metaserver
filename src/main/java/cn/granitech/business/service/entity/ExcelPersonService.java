package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.LayoutService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.person.ExcelPersonYXHelper;
import cn.granitech.util.person.entity.GenerateTemplate;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;



/**
 * @author: Xing ShenDa
 * @date: 2025/04/28
 * @version: 1.0.1
 * @description: Excel数据处理器
 */
@Service
public class ExcelPersonService extends BaseService {
    public final Logger log = LoggerFactory.getLogger(getClass());
    SimpleDateFormat simpleDateFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");


    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;


    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Autowired
    CallerContext callerContext;
    public static final String reference="Reference";
    public static final String option="Option";




    /**
     * @author: Xing ShenDa
     * @date: 2025/04/28
     * @version: 1.0.2
     * @description: 下载Excel模板-根据实体名称,指定字段名称进行下载
     * @param entityName
     * @param fields
     * @param request
     * @param response
     */
    public void downloadExcelTemplate(String entityName, List<String> fields,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldType(entityName, fields,null);
        downloadTheTemplate(entityName, excelEntityFieldType, response);
    }

    /**
     * 高速费下载模板自定义字段名称
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param includeSerialNumber
     * @param customLabels
     */
    public void highdownloadExcelTemplates(String entityName, List<String> fields,
                                      HttpServletRequest request,
                                      HttpServletResponse response,
                                      // 新增参数：是否需要序号列
                                      boolean includeSerialNumber,
                                           String customLabels) {
        List<String> customLabelList = new ArrayList<>();
        if (StringUtils.hasText(customLabels)) {
            customLabelList = Arrays.asList(customLabels.split(","));
        }
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldTypes(
                entityName, fields, null,customLabelList
        );

        // 将序号参数传递给实际生成方法
        highdownloadTheTemplates(entityName, excelEntityFieldType, response, includeSerialNumber);
    }

    /**
     * 违章下载模板自定义字段名称
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param customLabels
     */
    public void regudownloadExcelTemplates(String entityName, List<String> fields,
                                           HttpServletRequest request,
                                           HttpServletResponse response,
                                           String customLabels) {
        List<String> customLabelList = new ArrayList<>();
        if (StringUtils.hasText(customLabels)) {
            customLabelList = Arrays.asList(customLabels.split(","));
        }
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldTypes(
                entityName, fields, null,customLabelList
        );

        // 将序号参数传递给实际生成方法
        regudownloadTheTemplates(entityName, excelEntityFieldType, response);
    }

    /**
     * 保单下载模板自定义字段名称
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param customLabels
     */
    public void guaranteedownloadExcelTemplates(String entityName, List<String> fields,
                                           HttpServletRequest request,
                                           HttpServletResponse response,
                                           String customLabels) {
        List<String> customLabelList = new ArrayList<>();
        if (StringUtils.hasText(customLabels)) {
            customLabelList = Arrays.asList(customLabels.split(","));
        }
        // 获取Excel使用的实体类字段类型
        Map<String, Object> excelEntityFieldType = ExcelPersonYXHelper.getExcelEntityFieldTypes(
                entityName, fields, null,customLabelList
        );

        // 将序号参数传递给实际生成方法
        guaranteedownloadTheTemplates(entityName, excelEntityFieldType, response);
    }

    //下载模版方法
    public void downloadTheTemplate(String entityName,Map<String, Object> excelEntityFieldType,HttpServletResponse response){
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        // 创建导入数据的工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        // 设置导入数据的工作簿名称
        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) +"数据导入模板");
        // 列宽
        importDataSheet.setDefaultColumnWidth(20);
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
        // 定义初始行位置
        int rowNo = 0;
        // 获取字段集合
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // excel标题头内容
        List<Map<String, Object>> title = new ArrayList<>();
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();
        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put(ExcelPersonYXHelper.REQUIRED, fieldMap.get(ExcelPersonYXHelper.REQUIRED));
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
            title.add(titleMap);
        }
        // 判断是否有下拉框值
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            // 获取下拉框的名称
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            // 循环创建sheet进行生成下拉选择的值
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                // 获取值
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < title.size(); j++) {
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,importDataSheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
            }
        }
        // 设置标题头内容
        ExcelPersonYXHelper.setTableHeader(rowNo,importDataSheet,title,hssfStyle);
        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            // 设置响应类型
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);

            response.setHeader("Content-Filename", fullFileName);
            workbook.write(response.getOutputStream());
        }catch (Exception e){
            log.error("模版生成失败");
            e.printStackTrace();
        }finally {
            try {
                workbook.close();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     * 过桥费下载模板
     * @param entityName
     * @param excelEntityFieldType
     * @param response
     * @param includeSerialNumber
     */
    public void highdownloadTheTemplates(String entityName, Map<String, Object> excelEntityFieldType,
                                         HttpServletResponse response, boolean includeSerialNumber) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);

        SXSSFWorkbook workbook = new SXSSFWorkbook();

        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) +"数据导入模板");

        importDataSheet.setDefaultColumnWidth(20);

        CellStyle normalStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        normalStyle.setDataFormat(format.getFormat("General")); // 常规格式，兼容文本/数字
        normalStyle.setAlignment(HorizontalAlignment.CENTER);
        normalStyle.setLocked(false); // 业务列单元格设为非锁定

        // 2. 锁定样式（用于序号列，禁止编辑）
        CellStyle lockedStyle = workbook.createCellStyle();
        lockedStyle.cloneStyleFrom(normalStyle); // 复制基础样式
        lockedStyle.setLocked(false); // 关键：序号列单元格设为锁定


        int rowNo = 0;


        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);

        List<Map<String, Object>> title = new ArrayList<>();


        if (includeSerialNumber) {
            Map<String, Object> serialNumberTitle = new HashMap<>();
            serialNumberTitle.put(ExcelPersonYXHelper.REQUIRED, false); // 序号列非必填
            serialNumberTitle.put("label", "序号"); // 序号列标题
            serialNumberTitle.put("hasEdit", false); // 序号列不可编辑
            title.add(serialNumberTitle);
        }

        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();
        // 循环字段集合，添加原有字段标题
        for (Map<String, Object> fieldMap : fieldList) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put(ExcelPersonYXHelper.REQUIRED, fieldMap.get(ExcelPersonYXHelper.REQUIRED));
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)),
                        (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
            title.add(titleMap);
        }

        if (includeSerialNumber) {
            // 序号列（第0列）：默认样式设为锁定样式（新增行序号列仍禁止编辑）
            importDataSheet.setDefaultColumnStyle(0, lockedStyle);
            // 业务列（第1列及以后）：默认样式设为非锁定样式（新增行业务列可编辑）
            for (int col = 1; col < title.size(); col++) {
                importDataSheet.setDefaultColumnStyle(col, normalStyle);
            }
        } else {
            // 无序号列时，所有列默认设为非锁定样式
            for (int col = 0; col < title.size(); col++) {
                importDataSheet.setDefaultColumnStyle(col, normalStyle);
            }
        }

        // 调整下拉框索引（如果有序号列，原有列索引都要+1）
        if (includeSerialNumber && ObjectUtil.isNotEmpty(dropDownMap)) {
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                int index = -1;
                for(int j = 1; j < title.size(); j++) { // 跳过序号列（第0列）
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                if (index != -1) {
                    ExcelPersonYXHelper.createDropDownList(workbook, importDataSheet, true,
                            (i+1), dropDownName, valueList,
                            1, 10000, index, index);
                }
            }
        } else if (ObjectUtil.isNotEmpty(dropDownMap)) {
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                int index = -1;
                for(int j = 0; j < title.size(); j++) {
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                if (index != -1) {
                    ExcelPersonYXHelper.createDropDownList(workbook, importDataSheet, true,
                            (i+1), dropDownName, valueList,
                            1, 10000, index, index);
                }
            }
        }

        // 设置标题头内容（标题行用非锁定样式，避免标题无法选中）
        ExcelPersonYXHelper.setTableHeader(rowNo, importDataSheet, title, normalStyle);

        if (includeSerialNumber) {
            int startRow = rowNo + 1; // 标题行下方，生成1行公式模板行

            // 1. 生成第一行数据行（包含序号列+所有业务列）
            SXSSFRow firstDataRow = importDataSheet.createRow(startRow);

            // 1.1 序号列：应用锁定样式，设置自增公式
            SXSSFCell serialCell = firstDataRow.createCell(0);
            serialCell.setCellFormula("ROW()-1"); // 序号自增公式
            serialCell.setCellStyle(lockedStyle); // 锁定序号列，禁止编辑

            // 1.2 业务列：循环生成所有业务列，应用非锁定样式（与默认样式一致）
            int businessColumnIndex = 1; // 业务列从第1列开始（第0列是序号列）
            for (int i = 0; i < title.size() - 1; i++) { // title.size()-1：排除序号列
                SXSSFCell businessCell = firstDataRow.createCell(businessColumnIndex);
                businessCell.setCellStyle(normalStyle); // 非锁定样式，允许编辑
                businessColumnIndex++;
            }

            // 2. 工作表保护：仅锁定序号列，允许业务列编辑
            String password = ""; // 无密码保护（可自定义）
            importDataSheet.protectSheet(password);
            // 允许选择单元格和填充（确保序号列可下拉，兼容低版本POI）
            if (importDataSheet instanceof SXSSFSheet) {
                ((SXSSFSheet) importDataSheet).enableLocking();
            }
        }

        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            // 设置响应类型（标准Excel格式）
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
            // 处理文件名编码（兼容各浏览器）
            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);
            response.setHeader("Content-Filename", fullFileName);

            // 写入响应流
            workbook.write(response.getOutputStream());
        }catch (Exception e){
            log.error("模版生成失败", e);
            e.printStackTrace();
        }finally {
            try {
                workbook.close();
            }catch (Exception e){
                log.error("工作簿关闭失败", e);
                e.printStackTrace();
            }
        }
    }

    /**
     * 违章下载模板
     * @param entityName
     * @param excelEntityFieldType
     * @param response
     */
    public void regudownloadTheTemplates(String entityName, Map<String, Object> excelEntityFieldType,
                                         HttpServletResponse response) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        // 创建导入数据的工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        // 设置导入数据的工作簿名称
        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) +"数据导入模板");
        // 列宽
        importDataSheet.setDefaultColumnWidth(20);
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
        // 定义初始行位置
        int rowNo = 0;

        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // excel标题头内容
        List<Map<String, Object>> title = new ArrayList<>();
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();
        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put(ExcelPersonYXHelper.REQUIRED, fieldMap.get(ExcelPersonYXHelper.REQUIRED));
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
            title.add(titleMap);
        }
        // 判断是否有下拉框值
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            // 获取下拉框的名称
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            // 循环创建sheet进行生成下拉选择的值
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                // 获取值
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < title.size(); j++) {
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,importDataSheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
            }
        }
        // 设置标题头内容
        ExcelPersonYXHelper.setTableHeader(rowNo,importDataSheet,title,hssfStyle);
        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            // 设置响应类型
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);

            response.setHeader("Content-Filename", fullFileName);
            workbook.write(response.getOutputStream());
        }catch (Exception e){
            log.error("模版生成失败");
            e.printStackTrace();
        }finally {
            try {
                workbook.close();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     * 保单下载模板
     * @param entityName
     * @param excelEntityFieldType
     * @param response
     */
    public void guaranteedownloadTheTemplates(String entityName, Map<String, Object> excelEntityFieldType,
                                         HttpServletResponse response) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        // 创建导入数据的工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        // 设置导入数据的工作簿名称
        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) +"数据导入模板");
        // 列宽
        importDataSheet.setDefaultColumnWidth(20);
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
        // 定义初始行位置
        int rowNo = 0;

        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // excel标题头内容
        List<Map<String, Object>> title = new ArrayList<>();
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();
        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put(ExcelPersonYXHelper.REQUIRED, fieldMap.get(ExcelPersonYXHelper.REQUIRED));
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
            title.add(titleMap);
        }
        // 判断是否有下拉框值
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            // 获取下拉框的名称
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            // 循环创建sheet进行生成下拉选择的值
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                // 获取值
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < title.size(); j++) {
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,importDataSheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
            }
        }
        // 设置标题头内容
        ExcelPersonYXHelper.setTableHeader(rowNo,importDataSheet,title,hssfStyle);
        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            // 设置响应类型
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);

            response.setHeader("Content-Filename", fullFileName);
            workbook.write(response.getOutputStream());
        }catch (Exception e){
            log.error("模版生成失败");
            e.printStackTrace();
        }finally {
            try {
                workbook.close();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }


    /**
     * 导出功能
     * @param excelExportEntities
     * @param response
     * @return
     */
    public void exportExcel(ListQueryRequestBody excelExportEntities, HttpServletResponse response) throws IOException {
        String entityName = excelExportEntities.getMainEntity();
        String fileNames = excelExportEntities.getFieldsList();
        String modelName = excelExportEntities.getModelName();
        List<String> fileNameList = Arrays.stream(fileNames.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
        QuerySchema querySchema = excelExportEntities.querySchema();
        List<Map<String, Object>> resultList = crudService.queryListMap(querySchema,null);
        generateExcel(null,entityName,modelName,fileNameList, resultList,response);
    }


    /**数据填入并生成excel
     *
     * @param customTitleName //自定义标题名
     * @param entityName
     * @param modelName
     * @param fileNameList
     * @param exportData
     * @param response
     * @throws IOException
     */
    public void generateExcel(Map<String,Object> customTitleName,String entityName,String modelName, List<String> fileNameList, List<Map<String, Object>> exportData, HttpServletResponse response) throws IOException {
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
        //创建第一行 存储实体相关内容
        int rowNo=0;
        SXSSFRow rowKey = sheet.createRow(rowNo);
/*        rowKey.setHeight((short) 400);
        rowKey.setHidden(true);
        rowKey.createCell(0).setCellValue(entity.getName());
        rowKey.createCell(1).setCellValue(entity.getEntityCode());
        rowKey.createCell(2).setCellValue(entity.getLabel());*/



        Collection<Field> fieldSet1 = entity.getFieldSet();//当前实体中所有字段
        List<Map<String,Object>> fieldSet = ExcelPersonYXHelper.getEntityFields(entityName,modelName);
        allField.addAll(fieldSet);
        fieldSet1.stream().forEach(field -> {
            String name = field.getName(); // 提前获取 name

            // 检查 allField 中是否已存在相同 fieldName 的条目
            boolean exists = allField.stream()
                    .anyMatch(item -> name.equals(item.get("fieldName")));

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
        //设置标题
       rowKey = sheet.createRow(rowNo++);
        for (int i = 0; i < filterFileNameList.size(); i++) {
            SXSSFCell cell = rowKey.createCell(i);
            Map<String, Object> map = filterFileNameList.get(i);
            String fieldLabel = String.valueOf(map.get("fieldLabel"));//标题名称
            //判断是否需要自定义标题名称
            if(!CollectionUtils.isEmpty(customTitleName)){
                for (Map.Entry<String, Object> entry : customTitleName.entrySet()) {
                    String keyFieldName = entry.getKey();
                    String fieldName = String.valueOf(map.get("fieldName"));
                    if (fieldName.equals(keyFieldName)){
                        //自定义标题名称
                        fieldLabel=String.valueOf(entry.getValue());
                        map.put("fieldLabel",fieldLabel);

                    }
                }
            }
            cell.setCellValue(fieldLabel);//拿出标题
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
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,sheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
            }
        }
        //填充数据
        for (int i = 0; i < exportData.size(); i++) {
            SXSSFRow row = sheet.createRow(i + rowNo);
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
        }
        // 遍历所有列，自动调整列宽以适配标题内容
        for (int i = 0; i < filterFileNameList.size(); i++) {
            String fieldLabel = (String) filterFileNameList.get(i).get("fieldLabel");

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
        workbook.write(response.getOutputStream());
        workbook.dispose();
        workbook.close();
    }
    // 统计字符串中的中文字符数量
    public int countChineseChars(String str) {
        int count = 0;
        for (char c : str.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS) {
                count++;
            }
        }
        return count;
    }



    /**
     * 单表导入功能
     * @param entityName
     * @param file
     * @return
     */
    public List<Map<String,Object>> importExcelRetData(String entityName,Boolean isDirectlyImport, MultipartFile file) {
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
                       saveImportExcel(entityName, rowMap,workbook,isSaveOrUpdate);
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


    List<String> filterFieldType=Arrays.asList("Picture","File");
    //数据添加方法
    public void saveImportExcel(String entityName,Map<String,Object> dataMap,Workbook workbook,boolean isSaveOrUpdate) throws ParseException {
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
        Object fieldValue = entityRecord.getFieldValue(entity.getIdField().getName());
        //添加数据
        if (isSaveOrUpdate && !ObjectUtils.isEmpty(fieldValue)){//修改操作
            crudService.updateRecord(entityRecord);
        }else{//新增操作
            crudService.saveRecord(entityName, null, entityRecord);
           /* super.pm.insert(entityRecord);*/
        }
    }
    //添加数据到map集合
    public Map<String,Object> saveImportExcelMap(String entityName,Map<String,Object> dataMap,Workbook workbook){
        Map<String,Object> resultMap =new HashMap<>();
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

                if (ObjectUtil.isNotEmpty(value)){
                    if (!filterFieldType.contains(typeName)){
                        //这里需要判断字段类型 拿出实际值
                        Object valueByLabel = ExcelPersonYXHelper.convertDataTypes(value, typeName, key, workbook);
                        String name = field.getName();
                        //判断1对1引用类型 返回id和name
                        if (reference.equals(typeName)){
                            Map<String,Object> referenceValueMap =new HashMap<>();
                            referenceValueMap.put("id", valueByLabel);
                            referenceValueMap.put("name", value);
                            resultMap.put(name, referenceValueMap);
                        //判断option类型
                        }else if(option.equals(typeName)){
                            Map<String,Object> optionValueMap =new HashMap<>();
                            optionValueMap.put("label",value );
                            optionValueMap.put("value",valueByLabel );
                            resultMap.put(name, optionValueMap);
                        } else{
                            resultMap.put(name, valueByLabel);
                        }



                    }
                }
            }

        }
       return resultMap;
    }
    //导出数据
    public void exportData(String entityName,Map<String, Object> excelEntityFieldType,HttpServletResponse response){
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        // 创建导入数据的工作簿
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        // 设置导入数据的工作簿名称
        SXSSFSheet importDataSheet = workbook.createSheet(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_LABEL) +"数据导入模板");
        // 列宽
        importDataSheet.setDefaultColumnWidth(20);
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
        // 定义初始行位置
        int rowNo = 0;
/*        // 定义行
        SXSSFRow rowKey = null;
        // 定义列 存储实体code
        SXSSFCell cellCode = null;
        // 定义列 存储实体英文名称
        SXSSFCell cellName = null;
        // 获取第一行对象
        rowKey = importDataSheet.createRow(rowNo++);
        // 设置行高
        rowKey.setHeight((short) 400);
        // 隐藏第一行
        rowKey.setHidden(true);
        // 获取第一行第一列
        cellCode = rowKey.createCell(0);
        // 存储实体code
        cellCode.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_CODE)));
        // 获取第一行第二列
        cellName = rowKey.createCell(1);
        // 存放模型版本
        cellName.setCellValue(String.valueOf(excelEntityFieldType.get(ExcelPersonYXHelper.ENTITY_NAME)));*/
        // 获取字段集合
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) excelEntityFieldType.get(ExcelPersonYXHelper.FIELD_LIST);
        // excel标题头内容
        List<Map<String, Object>> title = new ArrayList<>();
        // 定义下拉数据源内容
        Map<String, List<Map<String,String>>> dropDownMap = new HashMap<>();
        // 循环字段集合
        for (Map<String, Object> fieldMap : fieldList) {
            Map<String, Object> titleMap = new HashMap<>();
            titleMap.put(ExcelPersonYXHelper.REQUIRED, fieldMap.get(ExcelPersonYXHelper.REQUIRED));
            titleMap.put("label", fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL));
            titleMap.put("name", fieldMap.get(ExcelPersonYXHelper.FIELD_NAME));
            titleMap.put("hasEdit", fieldMap.get(ExcelPersonYXHelper.FIELD_RESERVED));
            titleMap.put("type", fieldMap.get(ExcelPersonYXHelper.FIELD_type));
            titleMap.put("data", fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            if (ObjectUtil.isNotEmpty(fieldMap.get(ExcelPersonYXHelper.FIELD_DATA))) {
                dropDownMap.put(String.valueOf(fieldMap.get(ExcelPersonYXHelper.FIELD_LABEL)), (List<Map<String, String>>) fieldMap.get(ExcelPersonYXHelper.FIELD_DATA));
            }
            title.add(titleMap);
        }
        // 判断是否有下拉框值
        if (ObjectUtil.isNotEmpty(dropDownMap)) {
            // 获取下拉框的名称
            List<String> dropDownNameList = new ArrayList<>(dropDownMap.keySet());
            // 循环创建sheet进行生成下拉选择的值
            for (int i = 0; i < dropDownNameList.size(); i++) {
                String dropDownName = dropDownNameList.get(i);
                // 获取值
                List<Map<String,String>> valueList = dropDownMap.get(dropDownName.trim());
                // 获取下拉框的位置
                int index = -1;
                for(int j = 0; j < title.size(); j++) {
                    Map<String, Object> map = title.get(j);
                    if(String.valueOf(map.get("label")).trim().equals(dropDownName)) {
                        index = j;
                        break;
                    }
                }
                // 设置下拉框
                ExcelPersonYXHelper.createDropDownList(workbook,importDataSheet,true,(i+1),dropDownName,valueList,1, 10000, index,index);
            }
        }
        // 设置标题头内容
        ExcelPersonYXHelper.setTableHeader(rowNo,importDataSheet,title,hssfStyle);

        int dataStartRow = rowNo + 1; // 数据从第二行开始（假设第一行为标题）
        int rowNum = dataStartRow;
        String departmentId = callerContext.getDepartmentId();
        List<EntityRecord> assetsList = crudService.queryListRecord(entityName, String.format("department_id = '%s'", departmentId), null, null, null);
        for (EntityRecord assets : assetsList) {
            Row dataRow = importDataSheet.createRow(rowNum++);

            for (int i = 0; i < title.size(); i++) {
                String fieldName = (String) title.get(i).get("name"); // 获取字段名
                String type = (String) title.get(i).get("type"); // 获取字段名
                Cell cell = dataRow.createCell(i);

                // 根据字段类型设置值
                Object value = assets.getFieldValue(fieldName);

                if (value == null) {
                    cell.setCellValue("");
                } else if (type.equals("Option") || type.equals("Reference")) {
                    List<Map<String,Object>> dataList = (List<Map<String,Object>>) title.get(i).get("data");
                    Map<String,Object> optionMap = new HashMap<>();
                    for (Map<String, Object> data : dataList) {
                        optionMap.put(data.get("value").toString(),data.get("label"));
                    }
                    cell.setCellValue(optionMap.get(value.toString()).toString());
                } else {
                    cell.setCellValue(value.toString());
                }
            }
        }

        // 生成文件名
        String fileName = entity.getTags() + "-" + entity.getLabel()+"导入模版";
        String fullFileName = fileName + ".xlsx";

        try {
            // 设置响应类型
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

            String encodedFileName = URLEncoder.encode(fullFileName, StandardCharsets.UTF_8.toString());
            String contentDisposition = "attachment; filename=\"" + fullFileName + "\"; filename*=utf-8''" + encodedFileName;
            response.setHeader("Content-Disposition", contentDisposition);

            response.setHeader("Content-Filename", fullFileName);
            workbook.write(response.getOutputStream());
        }catch (Exception e){
            log.error("模版生成失败");
            e.printStackTrace();
        }finally {
            try {
                workbook.close();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

}
