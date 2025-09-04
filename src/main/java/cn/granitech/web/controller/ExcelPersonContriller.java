package cn.granitech.web.controller;

import cn.granitech.business.service.NotificationService;
import cn.granitech.business.service.entity.ExcelMasterSlaveService;
import cn.granitech.business.service.entity.ExcelPersonExpandService;
import cn.granitech.business.service.entity.ExcelPersonService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.util.person.ExcelPersonYXHelper;
import cn.granitech.util.person.entity.GenerateTemplate;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.granitech.web.pojo.ExportMasterSlaveDto;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import oracle.jdbc.proxy.annotation.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * @author: Xing ShenDa
 * @date: 2025/04/28
 * @version: 1.0.1
 * @description: Excel数据处理器
 */
@RestController
@RequestMapping("/excelPerson")
public class ExcelPersonContriller {

    private static final NotificationService notificationService = SpringHelper.getBean(NotificationService.class);

    @Autowired
    ExcelPersonService excelPersonService;
    @Autowired
    private ExcelMasterSlaveService excelMasterSlaveService;
    @Autowired
    ExcelPersonExpandService excelPersonExpandService;

    /**
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @author: Xing ShenDa
     * @date: 2025/04/28
     * @version: 1.0.2
     * @description: 下载Excel模板-根据实体名称,指定字段名称进行下载
     */
    @GetMapping("/downloadExcelTemplate")
    public void downloadExcelTemplate(@RequestParam("entityName") String entityName,
                                      @RequestParam(name = "fields", required = false) String fields,
                                      HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        excelPersonService.downloadExcelTemplate(entityName, fieldList, request, response);
    }

    /**
     * 高速费下载模板
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param includeSerialNumber
     * @param customLabels
     * @throws IOException
     */
    @GetMapping("/highdownloadExcelTemplates")
    public void highdownloadExcelTemplates(@RequestParam("entityName") String entityName,
                                      @RequestParam(name = "fields", required = false) String fields,
                                      HttpServletRequest request, HttpServletResponse response,
                                           @RequestParam(required = false, defaultValue = "false") boolean includeSerialNumber,
                                           @RequestParam(name = "customLabels", required = false) String customLabels) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        excelPersonService.highdownloadExcelTemplates(entityName, fieldList, request, response,includeSerialNumber,customLabels);
    }

    /**
     * 违章下载模板
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param customLabels
     * @throws IOException
     */
    @GetMapping("/regudownloadExcelTemplates")
    public void regudownloadExcelTemplates(@RequestParam("entityName") String entityName,
                                           @RequestParam(name = "fields", required = false) String fields,
                                           HttpServletRequest request, HttpServletResponse response,
                                           @RequestParam(name = "customLabels", required = false) String customLabels) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        excelPersonService.regudownloadExcelTemplates(entityName, fieldList, request, response,customLabels);
    }

    /**
     * 保单下载模板
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @param customLabels
     * @throws IOException
     */
    @GetMapping("/guaranteedownloadTheTemplates")
    public void guaranteedownloadTheTemplates(@RequestParam("entityName") String entityName,
                                           @RequestParam(name = "fields", required = false) String fields,
                                           HttpServletRequest request, HttpServletResponse response,
                                           @RequestParam(name = "customLabels", required = false) String customLabels) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        excelPersonService.guaranteedownloadExcelTemplates(entityName, fieldList, request, response,customLabels);
    }

    /**
     * @param entityName
     * @param file
     * @author: Xing ShenDa
     * @date: 2025/05/07
     * @version: 1.0.1
     * @description: 导入模板并返回表格数据
     */
    @PostMapping("/importExcelRetData")
    public ResponseBean importExcelRetData(@RequestParam("entityName") String entityName,
                                           @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                           MultipartFile file) throws Exception {
        if (!file.isEmpty()) {
            int begin = file.getOriginalFilename().indexOf(".");
            int last = file.getOriginalFilename().length();
            String type = file.getOriginalFilename().substring(begin + 1, last);
            if (!"xls".equals(type) && !"xlsx".equals(type)) {
                return ResponseHelper.fail("文件格式不符合要求");
            }
        }
        return ResponseHelper.ok(excelPersonService.importExcelRetData(entityName, isDirectlyImport, file));
    }

    /**
     * 导出
     *
     * @param excelExportEntities
     * @param response
     * @return
     * @throws Exception
     */
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestBody ListQueryRequestBody excelExportEntities,
                            HttpServletResponse response) throws Exception {

        excelPersonService.exportExcel(excelExportEntities, response);

    }

    /**
     * 下载主从结构excel模版
     *
     * @param generateTemplates
     * @param request
     * @param response
     * @throws IOException
     */
    @PostMapping("/downloadMasterSlaveExcelTemplate")
    public void downloadMasterSlaveExcelTemplate(@RequestBody List<GenerateTemplate> generateTemplates,
                                                 HttpServletRequest request, HttpServletResponse response) throws IOException {
        excelMasterSlaveService.downloadMasterSlaveExcelTemplate(generateTemplates, request, response);
    }

    @PostMapping("/downloadMasterSlaveExcelTemplates")
    public void downloadMasterSlaveExcelTemplates(@RequestBody List<GenerateTemplate> generateTemplates,
                                                 HttpServletRequest request, HttpServletResponse response) throws IOException {
        excelMasterSlaveService.downloadMasterSlaveExcelTemplates(generateTemplates, request, response);
    }

    /**
     * 主从结构导入功能
     *
     * @param file
     * @return
     */
    @PostMapping("/importMasterSlaveExcelRetData")
    public ResponseBean importMasterSlaveExcelRetData(MultipartFile file) {
        if (!file.isEmpty()) {
            int begin = file.getOriginalFilename().indexOf(".");
            int last = file.getOriginalFilename().length();
            String type = file.getOriginalFilename().substring(begin + 1, last);
            if (!"xls".equals(type) && !"xlsx".equals(type)) {
                return ResponseHelper.fail("文件格式不符合要求");
            }
        }
        excelMasterSlaveService.importMasterSlaveExcelRetData(file);
        return ResponseHelper.ok();
    }

    @PostMapping("/importMasterSlaveExcelRetDatas")
    public ResponseBean importMasterSlaveExcelRetDatas(MultipartFile file) {
        if (!file.isEmpty()) {
            int begin = file.getOriginalFilename().indexOf(".");
            int last = file.getOriginalFilename().length();
            String type = file.getOriginalFilename().substring(begin + 1, last);
            if (!"xls".equals(type) && !"xlsx".equals(type)) {
                return ResponseHelper.fail("文件格式不符合要求");
            }
        }
        excelMasterSlaveService.importMasterSlaveExcelRetDatas(file);
        return ResponseHelper.ok();
    }

    /**
     * 主从结构导出功能
     *
     * @param excelExportData
     * @param response
     * @return
     * @throws IOException
     */
    @PostMapping("/exportMasterSlaveExcel")
    public void exportMasterSlaveExcel(@RequestBody ExportMasterSlaveDto excelExportData,
                                       HttpServletResponse response) throws IOException {
        excelMasterSlaveService.exportMasterSlaveExcel(excelExportData.getListQueryRequestBody(), excelExportData.getGenerateTemplates(), response);
    }

    /**
     * 工资明细导入功能
     *
     * @param entityName
     * @param isDirectlyImport
     * @param file
     * @throws IOException
     */
    @PostMapping("/partyFeePaymentImportExcelRetData")
    public ResponseBean partyFeePaymentImportExcelRetData(@RequestParam("entityName") String entityName,
                                                          @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                                          @RequestParam("title") String title,
                                                          @RequestParam("distributionMonth") String distributionMonth,
                                                          @RequestParam("paymentDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date paymentDate,
                                                          MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.
                partyFeePaymentImportExcelRetData(entityName, title, distributionMonth, paymentDate, isDirectlyImport, file));
    }


    /**
     * 工资明细导出功能
     *
     * @param excelExportEntities
     * @param response
     * @throws Exception
     */
    @PostMapping("/exportOfSalaryDetails")
    public void exportOfSalaryDetails(@RequestBody ListQueryRequestBody excelExportEntities,
                                         HttpServletResponse response) throws Exception {

        excelPersonExpandService.exportOfSalaryDetails(excelExportEntities, response);

    }


    /**
     * 工资党费导出功能
     *
     * @param excelExportEntities
     * @param response
     * @throws Exception
     */
    @PostMapping("/salaryDetailsExportExcel")
    public void salaryDetailsExportExcel(@RequestBody ListQueryRequestBody excelExportEntities,
                                         HttpServletResponse response) throws Exception {

        excelPersonExpandService.salaryDetailsExportExcel(excelExportEntities, response);

    }

    /**
     * 工资党费下载excel模版
     *
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @throws IOException
     */
    @GetMapping("/partyFeePaymentDownloadExcelTemplate")
    public void partyFeePaymentDownloadExcelTemplate(@RequestParam("entityName") String entityName,
                                                     @RequestParam(name = "fields", required = false) String fields,
                                                     HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        excelPersonExpandService.partyFeePaymentDownloadExcelTemplate(entityName, fieldList, request, response);
    }

    /**
     * 工资党费下载excel模版
     *
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @throws IOException
     */
    @GetMapping("/equipmentInventoryDataDownloadExcelTemplate")
    public void equipmentInventoryDataDownloadExcelTemplate(@RequestParam("entityName") String entityName,
                                                            @RequestParam(name = "fields", required = false) String fields,
                                                            HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        Map<String, Integer> fieldMap = new LinkedHashMap<>();
        for (int i = 0; i < fieldList.size(); i++) {
            fieldMap.put(fieldList.get(i), i + 1); // 从1开始排序
        }
        excelPersonExpandService.equipmentInventoryDataDownloadExcelTemplate(entityName, fieldMap, request, response);
    }

    /**
     * @param entityName
     * @param file
     * @author: Xing ShenDa
     * @date: 2025/05/07
     * @version: 1.0.1
     * @description: 导入模板并返回表格数据
     */
    @PostMapping("/formImportExcelRetData/{entityName}")
    public ResponseBean formImportExcelRetData(@PathVariable("entityName") String entityName,
                                               MultipartFile file) throws Exception {
        if (!file.isEmpty()) {
            int begin = file.getOriginalFilename().indexOf(".");
            int last = file.getOriginalFilename().length();
            String type = file.getOriginalFilename().substring(begin + 1, last);
            if (!"xls".equals(type) && !"xlsx".equals(type)) {
                return ResponseHelper.fail("文件格式不符合要求");
            }
        }
        return ResponseHelper.ok(excelPersonService.importExcelRetData(entityName, false, file));
    }


    /**
     * 导出当前单位现有资产
     *
     * @param entityName
     * @param fields
     * @param request
     * @param response
     * @throws IOException
     */
    @GetMapping("/exportEquipAssets")
    public void exportEquipAssets(@RequestParam("entityName") String entityName,
                                  @RequestParam(name = "fields", required = false) String fields,
                                  HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("entityName must be not null!");
        }
        List<String> fieldList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(fields)) {
            fieldList = Arrays.asList(fields.split(","));
        }
        Map<String, Integer> fieldMap = new LinkedHashMap<>();
        for (int i = 0; i < fieldList.size(); i++) {
            fieldMap.put(fieldList.get(i), i + 1); // 从1开始排序
        }
        excelPersonExpandService.exportEquipAssets(entityName, fieldMap, request, response);
    }

    /**
     * 被装个人净尺寸导入功能
     *
     * @param entityName
     * @param isDirectlyImport
     * @param file
     * @throws IOException
     */
    @PostMapping("/importPersonalNetSizeExcelRetData")
    public ResponseBean importPersonalNetSizeExcelRetData(@RequestParam("entityName") String entityName,
                                                          @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                                          MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.
                importPersonalNetSizeExcelRetData(entityName, isDirectlyImport, file));

    }

    /**
     * 体检结果下载模版
     * @param physicalExaminationBatch
     * @param request
     * @param response
     * @throws IOException
     */
    @GetMapping("/generatePhysicalExaminationTemplate")
    public void generatePhysicalExaminationTemplate(@RequestParam("physicalExaminationBatch") String physicalExaminationBatch,
                                                     HttpServletRequest request, HttpServletResponse response) throws IOException {
        excelPersonExpandService.generatePhysicalExaminationTemplate(physicalExaminationBatch, request, response);
    }

    /**
     * 体检结果导入
     * @throws IOException
     */
    @PostMapping("/importPhysicalExaminationResults")
    public ResponseBean importPhysicalExaminationResults(@RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                                 MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importPhysicalExaminationResults(isDirectlyImport, file));
    }

    /**
     * 车辆加油情况导入
     * @throws IOException
     */
    @PostMapping("/importExcelRefuelData")
    public ResponseBean importExcelRefuelData(@RequestParam("entityName") String entityName,
            @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                     MultipartFile file) throws Exception {
            return ResponseHelper.ok(excelPersonExpandService.importExcelRefuelData(entityName,isDirectlyImport, file));
    }




    /**
     * 车辆维修单导入
     * @throws IOException
     */
    @PostMapping("/importRepair")
    public ResponseBean importRepair(@RequestParam("entityName") String entityName,@RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                                         MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importRepair(entityName,isDirectlyImport, file));
    }


    /**
     * 车辆充电单导入
     * @throws IOException
     */
    @PostMapping("/importCharing")
    public ResponseBean importCharing(@RequestParam("entityName") String entityName,
            @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                     MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importCharing(entityName,isDirectlyImport, file));
    }


    /**
     * 车辆保单导入
     * @throws IOException
     */
    @PostMapping("/importGuaratee")
    public ResponseBean importGuaratee(@RequestParam("entityName") String entityName,
            @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                      MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importGuaratee(entityName,isDirectlyImport, file));
    }

    /**
     * 车辆过桥费导入
     * @throws IOException
     */
    @PostMapping("/importHigh")
    public ResponseBean importHigh(@RequestParam("entityName") String entityName,
                                       @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                       MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importHigh(entityName,isDirectlyImport, file));
    }

    /**
     * 车辆违章费导入
     * @throws IOException
     */
    @PostMapping("/importregulation")
    public ResponseBean importregulation(@RequestParam("entityName") String entityName,
                                   @RequestParam("isDirectlyImport") Boolean isDirectlyImport,
                                   MultipartFile file) throws IOException {
        return ResponseHelper.ok(excelPersonExpandService.importregulation(entityName,isDirectlyImport, file));
    }

    //导出采购供应商的相关数据
    @RequestMapping(value = "/exportTheRelevant", method = RequestMethod.GET)
    public void exportTheRelevantDataOfThePurchasingSuppliers(@RequestParam(name="supplierId") String supplierId,
                                                              HttpServletResponse response) throws IOException {
        excelPersonExpandService.exportTheRelevantDataOfThePurchasingSuppliers(supplierId,response);
    }
}