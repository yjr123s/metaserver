package cn.granitech.business.extend.excel;

import cn.granitech.variantorm.metadata.ID;

/**
 * Excel导入详情记录
 * @Author KanXiangGui
 * @Date 2023/9/12
 * @Description
 */
public class ExcelTraceLog {

    public static final int SKIP = 1;
    public static final int CREATED = 2;
    public static final int UPDATED = 3;
    public static final int ERROR = 4;
    /**
     * 类型
     */
    private int type;
    /**
     * 行数
     */
    private int rowNo;
    /**
     * 记录ID
     */
    private ID recordId;
    /**
     * 信息
     */
    private String message;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getRowNo() {
        return rowNo;
    }

    public void setRowNo(int rowNo) {
        this.rowNo = rowNo;
    }

    public ID getRecordId() {
        return recordId;
    }

    public void setRecordId(ID recordId) {
        this.recordId = recordId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
