package cn.granitech.web.pojo;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.web.pojo.approval.node.NodeRole;

import java.util.List;

/**
 * 添加多应用字段数据body
 *
 * @Author KanXiangGui
 * @Date 2023/10/11
 * @Description
 */
public class ReferenceList {

    /**
     * 主数据Id
     */
    private ID id;
    /**
     * 引用记录Id
     */
    private List<IDName> idNameList;


    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    public List<IDName> getIdNameList() {
        return idNameList;
    }

    public void setIdNameList(List<IDName> idNameList) {
        this.idNameList = idNameList;
    }
}
