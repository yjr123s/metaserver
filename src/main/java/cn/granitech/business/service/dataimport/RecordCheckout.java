package cn.granitech.business.service.dataimport;


import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.business.extend.excel.Cell;
import cn.granitech.util.RegexHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.hutool.core.date.DateException;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReUtil;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;


/**
 * 从 Cell[] 中解析结果 Record
 *
 * @Author Kan XiangGui
 * @Date 2023/8/25
 * @Description
 */

public class RecordCheckout {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static final String MVAL_SPLIT = "[,，;；]";

    final private List<String> traceLogs = new ArrayList<>();

    final private Map<Field, Integer> fieldsMapping;

    protected RecordCheckout(Map<Field, Integer> fieldsMapping) {
        this.fieldsMapping = fieldsMapping;
    }

    /**
     * @param record
     * @param row
     * @return
     */
    public EntityRecord checkout(EntityRecord record, Cell[] row) {
        for (Map.Entry<Field, Integer> e : this.fieldsMapping.entrySet()) {
            int cellIndex = e.getValue();
            if (cellIndex >= row.length) continue;

            Cell cellValue = row[cellIndex];
            if (cellValue == Cell.NULL || cellValue.isEmpty()) {
                continue;
            }
            Field field = e.getKey();
            Object value = checkoutFieldValue(field, cellValue, true);

            if (value != null) {
                record.setFieldValue(field.getName(), value);
            } else {
                putTraceLog(cellValue, "异常字段：" + field.getName() + "，value：" + value);
            }
        }
        return record;
    }

    /**
     * 验证格式，如邮箱/URL等
     *
     * @param field
     * @param cell
     * @param validate
     * @return
     */
    protected Object checkoutFieldValue(Field field, Cell cell, boolean validate) {
        final FieldType dt = field.getType();

        if (dt == FieldTypes.INTEGER) {
            return cell.asInt();
        } else if (dt == FieldTypes.DECIMAL || dt == FieldTypes.MONEY) {
            return cell.asBigDecimal();
        } else if (dt == FieldTypes.DATE || dt == FieldTypes.DATETIME) {
            return checkoutDateValue(cell);
        } else if (dt == FieldTypes.OPTION) {
            return checkoutOptionValue(field, cell);
        } else if (dt == FieldTypes.REFERENCE) {
            return checkoutReferenceValue(field, cell);
        } else if (dt == FieldTypes.REFERENCELIST) {
            return checkoutN2NReferenceValue(field, cell);
        } else if (dt == FieldTypes.BOOLEAN) {
            return cell.asBool() || "是".equals(cell.asString()) || "Y".equalsIgnoreCase(cell.asString());
        } else if (dt == FieldTypes.FILE || dt == FieldTypes.PICTURE) {
            return checkoutFileOrImage(cell);
        } else if (dt == FieldTypes.PERCENT) {
            return checkoutPercentValue(cell);
        }
        String text = cell.asString();
        if (text != null) text = text.trim();

        // 格式验证
        if (validate) {
            if (dt == FieldTypes.EMAIL) {
                return RegexHelper.isEmail(text) ? text : null;
            } else if (dt == FieldTypes.URL) {
                return RegexHelper.isUrl(text) ? text : null;
            }
        }

        return text;
    }

    protected Integer checkoutPercentValue(Cell cell) {
        final String val = cell.asString();
        return ReUtil.getFirstNumber(val);
    }

    protected Integer checkoutOptionValue(Field field, Cell cell) {
        final String val = cell.asString();
        OptionManagerService optionManagerService = SpringHelper.getBean(OptionManagerService.class);
        List<OptionModel> optionList = optionManagerService.getOptionList(field.getOwner().getName(), field.getName());
        for (OptionModel optionModel : optionList) {
            String label = optionModel.getLabel();
            if (label.equals(val.trim())) {
                return optionModel.getValue();
            }
        }
        return null;
    }


    protected ID checkoutReferenceValue(Field field, Cell cell) {
        final String val = cell.asString();
        try {
            if(StringUtils.isNotBlank(val) && ID.isId(val) && ID.valueOf(val).getEntityCode() == field.getReferTo().iterator().next().getEntityCode()){
                return ID.valueOf(val);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        final Entity refEntity = field.getReferTo().iterator().next();
        CrudService crudService = SpringHelper.getBean(CrudService.class);
        ID referenceId = crudService.queryReferenceIdByName(refEntity, val);
        if (referenceId == null) {
            log.warn("Reference ID `{}` not exists", val);
            return null;
        }
        return referenceId;
    }

    protected ID[] checkoutN2NReferenceValue(Field field, Cell cell) {
        final String val = cell.asString();

        Set<ID> ids = new LinkedHashSet<>();
        for (String s : val.split(MVAL_SPLIT)) {
            ID id = checkoutReferenceValue(field, new Cell(s, cell.getRowNo(), cell.getColumnNo()));
            if (id != null) ids.add(id);
        }
        return ids.toArray(new ID[0]);
    }

    protected Date checkoutDateValue(Cell cell) {
        String date2str = cell.asString();
        Date date = cell.asDate();
        if (date != null) return date;
        try {
            DateTime dt = DateUtil.parse(date2str);
            if (dt != null) date = dt.toSqlDate();
        } catch (DateException ignored) {

        }
        return date;
    }

    protected String checkoutFileOrImage(Cell cell) {
        final String val = cell.asString();
        List<String> urls = new ArrayList<>();
        for (String s : val.split(MVAL_SPLIT)) {
            if (RegexHelper.isUrl(s)) urls.add(s);
        }
        return urls.isEmpty() ? null : JSON.toJSON(urls).toString();
    }


    /**
     * @return
     */
    public List<String> getTraceLogs() {
        return traceLogs;
    }

    private void putTraceLog(Cell cell, String log) {
        // A1 A2 ...
        int num = cell.getColumnNo();
        StringBuilder name = new StringBuilder();
        while (num >= 0) {
            int remainder = num % 26;
            name.insert(0, (char) (remainder + 65));
            //noinspection IntegerDivisionInFloatingPointContext
            num = (int) Math.floor(num / 26) - 1;
        }
        name.append(cell.getRowNo() + 1);
        traceLogs.add(name + ":" + log);
    }
}
