package cn.granitech.web.pojo;

import cn.granitech.variantorm.pojo.Pagination;

import java.io.Serializable;
import java.util.List;

/**
 * @author Kan XiangGui
 * @date 2023-07-06
 * @Description
 */
public class PageData<T> extends Pagination implements Serializable {

    private static final long serialVersionUID = 1L;

    private PageData() {

    }

    public PageData(Pagination pagination) {
        this.setPageNo(pagination.getPageNo() == null ? 1 : pagination.getPageNo());
        this.setPageSize(pagination.getPageSize() == null ? 10 : pagination.getPageSize());
    }

    /**
     * 查询数据集合
     */
    private List<T> pageData;

    public List<T> getPageData() {
        return pageData;
    }

    public void setPageData(List<T> pageData) {
        this.pageData = pageData;
    }
}
