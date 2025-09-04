package cn.granitech.util;

import cn.granitech.variantorm.pojo.UploadItem;
import cn.granitech.web.enumration.UploadTypeEnum;
import cn.granitech.web.pojo.UploadDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 图片相关工具类
 */
public class PictureHelper {
    private static final Logger log = LoggerFactory.getLogger(PictureHelper.class);

    public static byte[] getPictureByte(UploadItem item){
        String path = item.getUrl().substring(UploadTypeEnum.Picture.getUrlPrefix().length());
        try {
            return Files.readAllBytes(Paths.get(SpringHelper.getBean(UploadDir.class).getImgDir() + path));
        } catch (IOException e) {
            log.error("获取图片文件异常",e);
            return null;
        }
    };







}
