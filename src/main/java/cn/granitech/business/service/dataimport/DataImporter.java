package cn.granitech.business.service.dataimport;

import cn.granitech.business.extend.excel.Cell;
import cn.granitech.business.extend.excel.ExcelTraceLog;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.task.HeavyTask;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.MetadataHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据导入实现类
 *
 * @Author Kan XiangGui
 * @Date 2023/8/25
 * @Description
 */
public class DataImporter extends HeavyTask<Integer> {


    private final ImportRule rule;

    private final List<ExcelTraceLog> traceLogs = new ArrayList<>();

    private String cellTraces = null;

    /**
     * @param rule
     */
    public DataImporter(ImportRule rule) {
        this.rule = rule;
    }

    @Override
    public Integer execute() {
        List<Cell[]> rows = new DataFileParser(rule.getSourceFile()).parse();
        this.setTotal(rows.size() - 1);

        CrudService crudService = SpringHelper.getBean(CrudService.class);

        for (final Cell[] row : rows) {

            if (isInterrupt()) {
                this.setInterrupted();
                break;
            }
            Cell fc = row == null || row.length == 0 ? null : row[0];
            if (fc == null || fc.getRowNo() == 0) continue;
            ExcelTraceLog excelTraceLog = new ExcelTraceLog();
            try {
                EntityRecord newRecord = crudService.newRecord(rule.getToEntity().getName());
                EntityRecord record = checkoutRecord(row, newRecord);
                excelTraceLog.setRowNo(fc.getRowNo());
                if (record == null) {
                    excelTraceLog.setType(ExcelTraceLog.SKIP);
                } else {
                    boolean isNew = record.id() == null;
                    if(isNew){
                        crudService.create(record);
                    } else {
                        crudService.update(record);
                    }
                    this.addSucceeded();
                    excelTraceLog.setType(isNew ? ExcelTraceLog.CREATED : ExcelTraceLog.UPDATED);
                    excelTraceLog.setRecordId(record.id());
                    excelTraceLog.setMessage(cellTraces);
                }
            } catch (Exception ex) {
                excelTraceLog.setType(ExcelTraceLog.ERROR);
                excelTraceLog.setMessage(ex.getMessage());
                ex.printStackTrace();
            } finally {
                traceLogs.add(excelTraceLog);
            }
            this.addCompleted();
        }
        return this.getSucceeded();
    }


    @Override
    public void completedAfter() {
        super.setCompletedTime(DateUtil.date());
        File sourceFile = rule.getSourceFile();
        // 删除文件
        sourceFile.delete();
    }

    /**
     * @param row
     * @return
     */
    protected EntityRecord checkoutRecord(Cell[] row, EntityRecord recordHub) {
        // 解析数据
        RecordCheckout recordCheckout = new RecordCheckout(rule.getFieldsMapping());
        EntityRecord checkout = recordCheckout.checkout(recordHub, row);
        if (recordCheckout.getTraceLogs().isEmpty()) {
            cellTraces = null;
        } else {
            cellTraces = StringUtils.join(recordCheckout.getTraceLogs(), ", ");
        }
        // 检查重复
        if (rule.getRepeatOpt() < ImportRule.REPEAT_OPT_IGNORE) {
            final EntityRecord repeat = findRepeatedRecordId(rule.getRepeatFields(), recordHub);

            if (repeat != null && rule.getRepeatOpt() == ImportRule.REPEAT_OPT_SKIP) {
                return null;
            }
            if (repeat != null && rule.getRepeatOpt() == ImportRule.REPEAT_OPT_UPDATE) {
                //赋值原先ID
                checkout.setFieldValue(recordHub.getEntity().getIdField().getName(), repeat.id());
                for (String fieldName : recordHub.getValuesMap().keySet()) {
                    //排除系统字段
                    if (!MetadataHelper.isIgnoreFieldByName(fieldName)) {
                        checkout.setFieldValue(fieldName, recordHub.getValuesMap().get(fieldName));
                    }
                }
            }
        }
        return checkout;
    }


    /**
     * @param repeatFields
     * @param record
     * @return
     */
    protected EntityRecord findRepeatedRecordId(Field[] repeatFields, EntityRecord record) {
        Entity entity = record.getEntity();
        CrudService crudService = SpringHelper.getBean(CrudService.class);

        StringBuilder filter = new StringBuilder("1=1"); // 初始条件为 1=1
        String conditionTemplate = " [%s] = '%s' ";
        for (Field repeatField : repeatFields) {
            String fieldName = repeatField.getName();
            Object fieldValue = record.getFieldValue(fieldName);
            if(fieldValue == null){
                throw new ServiceException("重复判断字段为空");
            }
            String condition = String.format(conditionTemplate, fieldName, fieldValue.toString());
            filter.append(" AND ").append(condition);
        }

        return crudService.queryOneRecord(entity.getName(), filter.toString(), null, null);
    }

    /**
     * 错误日志
     *
     * @return
     */
    public List<ExcelTraceLog> getTraceLogs() {
        return traceLogs;
    }
}
