package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.extend.excel.Cell;
import cn.granitech.business.service.dataimport.DataExporter;
import cn.granitech.business.service.dataimport.DataFileParser;
import cn.granitech.business.service.dataimport.DataImporter;
import cn.granitech.business.service.dataimport.ImportRule;
import cn.granitech.business.task.HeavyTask;
import cn.granitech.business.task.TaskExecutors;
import cn.granitech.business.task.TaskResultState;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.constant.ReservedFields;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.*;
import cn.hutool.core.util.RandomUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;

/**
 * Excel数据处理
 *
 * @Author Kan XiangGui
 * @Date 2023/8/21
 * @Description
 */
@RestController
@RequestMapping("/excelData")
public class ExcelDataController {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    PersistenceManager pm;

    @Resource
    RedisUtil redisUtil;


    @Resource
    CrudController crudController;


    /**
     * 导出Excel数据临时存储到redis
     *
     * @throws Exception
     */
    @PostMapping("exportExcel")
    public ResponseBean exportExcel(@RequestBody ListQueryRequestBody requestBody) {
        String redisKey = RandomUtil.randomString(16);
        redisUtil.set(RedisKeyEnum.TMP_CACHE.getKey(redisKey), requestBody, 30L);
        return ResponseHelper.ok(redisKey);
    }

    /**
     * 获取实体字段
     *
     * @param entityCode     实体名称
     * @return
     */
    @GetMapping("queryEntityFields")
    public ResponseBean<List<Map<String, Object>>> queryEntityFields(int entityCode) {
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        List<Map<String, Object>> resultList = new ArrayList<>();
        entity.getFieldSet().forEach(field -> {
            if (field.getType() == FieldTypes.REFERENCELIST || field.getType() == FieldTypes.ANYREFERENCE
                    || field.getType() == FieldTypes.PRIMARYKEY) {
                return;
            }
            if(ReservedFields.isReservedField(entity.getName(), field.getName()) && !field.isMainDetailFieldFlag()){
                return;
            }
            resultList.add(EntityHelper.field2Map(field));
        });
        return ResponseHelper.ok(resultList);
    }


    /**
     * 导出Excel
     *
     * @throws Exception
     */
    @GetMapping("downloadExcelFile")
    public ResponseBean downloadExcelFile(HttpServletResponse response, String key) throws Exception {
        ListQueryRequestBody requestBody = redisUtil.get(RedisKeyEnum.TMP_CACHE.getKey(key));
        if (requestBody == null) {
            return ResponseHelper.fail("有效期已过!");
        }
        Entity entity = pm.getMetadataManager().getEntity(requestBody.getMainEntity());
        ResponseBean<ListQueryResult> responseBean = crudController.queryListMap(requestBody);
        ListQueryResult listQueryResult = responseBean.getData();
        DataExporter exporter = new DataExporter(listQueryResult.getDataList(), entity, requestBody.getFieldsList());
        //设置文件名称
        String encodeName = URLEncoder.encode(entity.getLabel(), "utf-8") + "-" + System.currentTimeMillis() + ".xlsx";
        response.addHeader("Content-Disposition", "attachment;filename=" + encodeName);
        response.addHeader("filename", encodeName);
        exporter.export(response.getOutputStream());
        redisUtil.remove(RedisKeyEnum.TMP_CACHE.getKey(key));
        return ResponseHelper.ok();
    }

    /**
     * 检查导入文件
     *
     * @param uploadFile
     * @return
     */
    @GetMapping("/check-file")
    @SystemRight(SystemRightEnum.RECYCLE_IMPORT_MANAGE)
    public ResponseBean checkFile(@RequestParam(value = "uploadFile") String uploadFile) {
        File tmp = getFileOfImport(uploadFile);
        if (tmp == null) {
            return ResponseHelper.fail("数据文件无效");
        }
        DataFileParser parser;
        Cell[] preview;
        try {
            parser = new DataFileParser(tmp);
            List<Cell[]> cells = parser.parse(0);
            preview = cells.get(0);
        } catch (Exception ex) {
            log.info("文件解析失败！异常信息={}", ex);
            return ResponseHelper.fail("无法解析数据，请检查数据文件格式");
        }
        return ResponseHelper.ok(preview);
    }

    /**
     * 开始导入
     *
     * @param importRequestBody
     * @return
     */
    @PostMapping("/import-submit")
    @SystemRight(SystemRightEnum.RECYCLE_IMPORT_MANAGE)
    public ResponseBean importSubmit(@RequestBody ImportRequestBody importRequestBody) {
        Entity entity = pm.getMetadataManager().getEntity(importRequestBody.getMainEntity());
        ImportRule importRule = ImportRule.parse(importRequestBody, entity);
        DataImporter importer = new DataImporter(importRule);
        String taskId = TaskExecutors.submit(importer, importRequestBody.getOwningUser());
        return ResponseHelper.ok(taskId);
    }

    /**
     * 导入异步任务进度
     *
     * @param taskId
     * @return
     */
    @GetMapping("/import-trace")
    @SystemRight(SystemRightEnum.RECYCLE_IMPORT_MANAGE)
    public ResponseBean importTrace(@RequestParam String taskId) {
        HeavyTask<?> task = TaskExecutors.get(taskId);
        if (task == null) {
            return ResponseHelper.fail("taskId is not found！");
        } else {
            return ResponseHelper.ok(((DataImporter) task).getTraceLogs());
        }
    }

    /**
     * 文件上传
     *
     * @param uploadFile
     * @param request
     * @return
     */
    @PostMapping("upload")
    @SystemRight(SystemRightEnum.RECYCLE_IMPORT_MANAGE)
    public ResponseBean upload(@RequestParam(value = "uploadFile") MultipartFile uploadFile, HttpServletRequest request) {
        File folder = new File(ImportRule.tempPath);
        //不是目录创建目录
        if (!folder.isDirectory()) {
            folder.mkdirs();
        }
        String oldName = uploadFile.getOriginalFilename();
        String newName = UUID.randomUUID() + (!oldName.contains(".") ? oldName : oldName.substring(oldName.lastIndexOf(".")));
        try {
            //在指定目录下保存文件
            uploadFile.transferTo(Paths.get(ImportRule.tempPath, newName));
        } catch (IOException e) {
            log.info("文件上传失败！异常信息={}", e);
            return ResponseHelper.fail(500, "上传失败");
        }
        Map<String, String> result = new HashMap<>();
        result.put("originalFilename", oldName);
        result.put("fileName", newName);
        return ResponseHelper.ok(result);
    }

    private File getFileOfImport(String filePath) {
        if (filePath.contains("%")) {
            try {
                filePath = URLDecoder.decode(filePath, StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
        }
        File tmp = new File(ImportRule.tempPath + filePath);
        return (!tmp.exists() || tmp.isDirectory()) ? null : tmp;
    }
}
