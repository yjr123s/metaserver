package cn.granitech.web.pojo;

import cn.granitech.variantorm.metadata.ID;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * 导入Excel请求体
 *
 * @Author Kan XiangGui
 * @Date 2023/8/18
 * @Description
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ImportRequestBody {
    /**
     * 文件
     */
    private String filePath;
    /**
     * 实体类
     */
    private String mainEntity;
    /**
     * 重复记录操作
     */
    private Integer repeatOpt;
    /**
     * 重复字段
     */
    private String [] repeatFields;
    /**
     * 记录归属用户
     */
    private ID owningUser;
    /**
     * 字段映射
     */
    private Map<String, Integer> fieldsMapping;

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getMainEntity() {
        return mainEntity;
    }

    public void setMainEntity(String mainEntity) {
        this.mainEntity = mainEntity;
    }

    public Integer getRepeatOpt() {
        return repeatOpt;
    }

    public void setRepeatOpt(Integer repeatOpt) {
        this.repeatOpt = repeatOpt;
    }

    public String[] getRepeatFields() {
        return repeatFields;
    }

    public void setRepeatFields(String[] repeatFields) {
        this.repeatFields = repeatFields;
    }

    public ID getOwningUser() {
        return owningUser;
    }

    public void setOwningUser(ID owningUser) {
        this.owningUser = owningUser;
    }

    public Map<String, Integer> getFieldsMapping() {
        return fieldsMapping;
    }

    public void setFieldsMapping(Map<String, Integer> fieldsMapping) {
        this.fieldsMapping = fieldsMapping;
    }
}
