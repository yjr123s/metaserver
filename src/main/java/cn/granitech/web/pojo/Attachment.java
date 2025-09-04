package cn.granitech.web.pojo;

import cn.granitech.variantorm.metadata.ID;

import java.math.BigDecimal;

/**
 * 附件pojo
 */
public class Attachment {


    /**
     * 文件
     */
    public final static String FILE_TYPE_FILE = "file";
    /**
     * 目录
     */
    public final static String FILE_TYPE_DIRECTORY = "directory";


    /**
     * 文件名称
     */
    ID attachmentId;

    /**
     * 文件名称
     */
    String fileName;

    /**
     * fileUrl
     */
    String fileUrl;

    /**
     * 文件大小  单位b
     */
    BigDecimal fileSize;

    /**
     * 所属记录
     */
    ID recordId;

    /**
     * 上级目录
     */
    ID parentDirectory;

    /**
     * 类型
     */
    String fileType;

    /**
     * 实体Code
     */
    Integer entityCode;


    public Integer getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(Integer entityCode) {
        this.entityCode = entityCode;
    }

    public ID getParentDirectory() {
        return parentDirectory;
    }

    public void setParentDirectory(ID parentDirectory) {
        this.parentDirectory = parentDirectory;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public ID getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(ID attachmentId) {
        this.attachmentId = attachmentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public BigDecimal getFileSize() {
        return fileSize;
    }

    public void setFileSize(BigDecimal fileSize) {
        this.fileSize = fileSize;
    }

    public ID getRecordId() {
        return recordId;
    }

    public void setRecordId(ID recordId) {
        this.recordId = recordId;
    }
}
