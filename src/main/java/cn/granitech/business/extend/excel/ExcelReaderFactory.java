package cn.granitech.business.extend.excel;


import cn.granitech.exception.ServiceException;

import javax.xml.stream.XMLStreamReader;
import java.io.Closeable;
import java.io.File;

/**
 * @Author Kan XiangGui
 * @Date 2023/8/17
 * @Description
 */
public class ExcelReaderFactory {

    /**
     * @param excel
     * @return
     * @throws ServiceException
     */
    public static ExcelReader create(File excel) throws ServiceException {
        if (excel != null && excel.getName().endsWith(".xlsx")) {
            return new XExcelReader(excel);
        } else if (excel != null && excel.getName().endsWith(".xls")) {
            return new ExcelReader(excel);
        } else {
            throw new ServiceException("无效Excel文件: %s" , excel.getPath());
        }
    }

    /**
     * @param closeable
     */
    public static void close(Closeable closeable) {
        try {
            if (closeable != null) {
                closeable.close();
            }
        } catch (Exception ignore) {
        }
    }

    /**
     * @param reader
     */
    protected static void close(XMLStreamReader reader) {
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (Exception ignore) {
        }
    }
}
