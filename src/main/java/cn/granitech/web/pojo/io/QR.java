package cn.granitech.web.pojo.io;

/**
 * 二维码属性类
 */
public class QR {

    String url;

    Integer width;

    Integer height;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getWidth() {
        return width==null?200:width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height==null?200:height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }
}
