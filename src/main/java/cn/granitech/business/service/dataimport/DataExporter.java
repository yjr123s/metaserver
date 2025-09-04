package cn.granitech.business.service.dataimport;

import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.metadata.FieldType;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.pojo.*;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据导出
 *
 * @Author Kan XiangGui
 * @Date 2023/8/17
 * @Description
 */
public class DataExporter {

    /**
     * 最大行数
     */
    public static final int MAX_ROWS = 65535 - 1;

    final private List<Map<String, Object>> queryData;

    final private Entity dataEntity;

    final private List<String> selectFields;

    // 字段
    private List<Field> headFields = new ArrayList<>();

    /**
     * @param queryData
     * @param selectFields
     */
    public DataExporter(List<Map<String, Object>> queryData, Entity dataEntity, String selectFields) {
        this.queryData = queryData;
        this.dataEntity = dataEntity;
        this.selectFields = Arrays.stream(selectFields.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }


    /**
     * 导出CSV或Excel
     *
     * @return
     */
    public void export(OutputStream outputStream) {
        final List<String> head = this.buildHead(dataEntity);
//        File file = new File("D:\\tmp/", String.format("EXPORT-%d.xls", System.currentTimeMillis()));
        // Excel
        List<List<String>> head4Excel = new ArrayList<>();
        for (String h : head) {
            head4Excel.add(Collections.singletonList(h));
        }
        EasyExcel.write(outputStream)
                //列宽
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                //样式
                .registerWriteHandler(this.buildExcelStyle())
                //sheet名称
                .sheet(dataEntity.getLabel())
                //列头名称
                .head(head4Excel).doWrite(this.buildData());
//        return file;
    }

    /**
     * 表头
     *
     * @return
     */
    protected List<String> buildHead(Entity entity) {
        List<String> headList = new ArrayList<>();
        for (String fieIdName : selectFields) {
            Field field = getRerField(entity, fieIdName);
            headFields.add(field);
            headList.add(field.getLabel());
        }
        return headList;
    }


    private Field getRerField(Entity entity, String name) {
        int dotIndex = name.indexOf('.');
        if (dotIndex != -1) {
            String referEntity = name.substring(0, dotIndex);
            String referField = name.substring(dotIndex + 1);
            entity = entity.getField(referEntity).getReferTo().stream().findFirst().orElse(null);
            return getRerField(entity, referField);
        }
        return entity.getField(name);
    }

    /**
     * 內容
     *
     * @return
     */
    protected List<List<String>> buildData() {

        final String labelNop = "[无权限]";
        final String labelUns = "[暂不支持]";

        List<List<String>> dataList = new ArrayList<>();
        for (Map<String, Object> rowMap : queryData) {
            List<String> cellVals = new ArrayList<>();
            for (int i = 0; i < headFields.size(); i++) {
                FieldType dt = headFields.get(i).getType();
                Object cellVal = rowMap.get(selectFields.get(i));
                if (cellVal == null) {
                    cellVals.add(StringUtils.EMPTY);
                    continue;
                }
                if (dt == FieldTypes.FILE || dt == FieldTypes.PICTURE) {
                    cellVal = labelUns;
                } else if (dt == FieldTypes.DECIMAL || dt == FieldTypes.INTEGER) {
                    cellVal = cellVal.toString().replaceAll("[^0-9|^.-]", "");  // 仅保留数字
                } else if (dt == FieldTypes.DATETIME) {
                    cellVal = DateUtil.format((Date) cellVal, DatePattern.NORM_DATETIME_FORMAT);
                }  else if (dt == FieldTypes.DATE) {
                    cellVal = DateUtil.format((Date) cellVal, DatePattern.NORM_DATE_FORMAT);
                } else if (dt == FieldTypes.REFERENCE || dt == FieldTypes.ANYREFERENCE) {
                    cellVal = ((IDName) cellVal).getName();
                } else if (dt == FieldTypes.OPTION || dt == FieldTypes.STATUS) {
                    cellVal = ((OptionModel) cellVal).getLabel();
                }
                if (cellVal instanceof List) {
                    List<?> list = (List<?>) cellVal;
                    if (!list.isEmpty()) {
                        Object obj = list.get(0);
                        // 检查列表中的元素是否为IDName类型
                        if (obj instanceof IDName) {
                            cellVal = list.stream().map(element -> ((IDName) element).getName()).collect(Collectors.joining(","));
                        //目前存在地区字段
                        } else if (obj instanceof String) {
                            // 如果列表中的元素已经是字符串类型，则可能需要将其转换为由逗号分隔的字符串
                            cellVal = list.stream().map(Object::toString).collect(Collectors.joining(","));
                        }
                    }
                }
                cellVals.add(cellVal == null ? null : cellVal.toString());
            }
            dataList.add(cellVals);
        }
        return dataList;
    }


    /**
     * Excel 样式
     *
     * @return
     */
    private HorizontalCellStyleStrategy buildExcelStyle() {
        WriteFont baseFont = new WriteFont();
        baseFont.setFontHeightInPoints((short) 11);
        baseFont.setColor(IndexedColors.BLACK.getIndex());

        // 头
        WriteCellStyle headStyle = new WriteCellStyle();
        headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headStyle.setWriteFont(baseFont);
        // 内容
        WriteCellStyle contentStyle = new WriteCellStyle();
        contentStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        // 这里需要指定 FillPatternType 为 FillPatternType.SOLID_FOREGROUND 不然无法显示背景颜色
        // 头默认了 FillPatternType 所以可以不指定
        contentStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
        contentStyle.setWriteFont(baseFont);
        contentStyle.setBorderBottom(BorderStyle.THIN);
        contentStyle.setBorderRight(BorderStyle.THIN);
        return new HorizontalCellStyleStrategy(headStyle, contentStyle);
    }

}
