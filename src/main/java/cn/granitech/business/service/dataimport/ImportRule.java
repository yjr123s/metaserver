package cn.granitech.business.service.dataimport;

import cn.granitech.util.AssertHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.web.controller.ExcelDataController;
import cn.granitech.web.pojo.ImportRequestBody;
import cn.granitech.web.pojo.UploadDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 导入规则
 *
 * @Author Kan XiangGui
 * @Date 2023/8/21
 * @Description
 */
public class ImportRule {

    private static final Logger LOG = LoggerFactory.getLogger(ImportRule.class);
    /**
     * 覆盖更新
     */
    public static final int REPEAT_OPT_UPDATE = 1;
    /**
     * 跳过
     */
    public static final int REPEAT_OPT_SKIP = 2;
    /**
     * 仍旧导入
     */
    public static final int REPEAT_OPT_IGNORE = 3;
    /**
     * 临时地址
     */
    public static final String EXCEL_PATH = "/excelData/";

    final public static String tempPath = SpringHelper.getBean(UploadDir.class).getFileDir() + ImportRule.EXCEL_PATH;

    private File sourceFile;
    private Entity toEntity;

    private int repeatOpt;
    private Field[] repeatFields;

    private ID defaultOwningUser;

    private Map<Field, Integer> fieldsMapping;

    /**
     * @param sourceFile
     * @param toEntity
     * @param repeatOpt
     * @param repeatFields
     * @param defaultOwningUser
     * @param fieldsMapping
     */
    protected ImportRule(File sourceFile, Entity toEntity, int repeatOpt, Field[] repeatFields, ID defaultOwningUser, Map<Field, Integer> fieldsMapping) {
        this.sourceFile = sourceFile;
        this.toEntity = toEntity;
        this.repeatOpt = repeatOpt;
        this.repeatFields = repeatFields;
        this.defaultOwningUser = defaultOwningUser;
        this.fieldsMapping = fieldsMapping;
    }

    public File getSourceFile() {
        return sourceFile;
    }

    public Entity getToEntity() {
        return toEntity;
    }

    public int getRepeatOpt() {
        return repeatOpt;
    }

    public Field[] getRepeatFields() {
        return repeatFields;
    }

    public ID getDefaultOwningUser() {
        return defaultOwningUser;
    }

    public Map<Field, Integer> getFieldsMapping() {
        return fieldsMapping;
    }


    // --

    /**
     * 解析导入规则
     *
     * @throws IllegalArgumentException
     */
    public static ImportRule parse(ImportRequestBody importRequestBody, Entity entity) throws IllegalArgumentException {
        AssertHelper.isNotNull(importRequestBody.getMainEntity(), "Node `entity` cannot be null");
        AssertHelper.isNotNull(importRequestBody.getFilePath(), "Node `file` cannot be null");
        AssertHelper.isNotNull(importRequestBody.getRepeatOpt(), "Node `repeat_opt` cannot be null");
        AssertHelper.isNotNull(importRequestBody.getFieldsMapping(), "Node `fields_mapping` cannot be null");
        File file = new File(tempPath + importRequestBody.getFilePath());

        // from TestCase
        if (!file.exists()) {
            URL fileUrl = ImportRule.class.getClassLoader().getResource(importRequestBody.getFilePath());
            if (fileUrl != null) {
                try {
                    file = new File(fileUrl.toURI());
                } catch (URISyntaxException e) {
                    throw new IllegalArgumentException("File not found : " + file, e);
                }
            }
            LOG.warn("Use file not found : " + file);
        }
        if (!file.exists()) {
            throw new IllegalArgumentException("File not found : " + file);
        }

        int repeatOpt = importRequestBody.getRepeatOpt();
        Field[] repeatFields = null;
        if (repeatOpt != 3) {
            AssertHelper.isNotNull(importRequestBody.getRepeatFields(), "Node `repeat_fields`");
            Set<Field> rfs = new HashSet<>();
            for (String repeatField : importRequestBody.getRepeatFields()) {
                rfs.add(entity.getField(repeatField));
            }
            AssertHelper.isTrue(!rfs.isEmpty(), "Node `repeat_fields`");
            repeatFields = rfs.toArray(new Field[0]);
        }

        ID user = importRequestBody.getOwningUser();
        ID ownUser = ID.isId(user) ? ID.valueOf(user) : null;
        Map<String, Integer> fieldsMapping = importRequestBody.getFieldsMapping();
        Map<Field, Integer> filedsMapping = new HashMap<>();

        for (Map.Entry<String, Integer> e : fieldsMapping.entrySet()) {
            filedsMapping.put(entity.getField(e.getKey()), e.getValue());
        }
        return new ImportRule(file, entity, repeatOpt, repeatFields, ownUser, filedsMapping);
    }
}
