/*!
Copyright (c) REBUILD <https://getrebuild.com/> and/or its owners. All rights reserved.

rebuild is dual-licensed under commercial and open source licenses (GPLv3).
See LICENSE and COMMERCIAL in the project root for license information.
*/

package cn.granitech.business.service.dataimport;

import cn.granitech.business.extend.excel.Cell;
import cn.granitech.util.ExcelHelper;

import java.io.File;
import java.util.List;

/**
 * 文件解析
 *
 * @Author Kan XiangGui
 * @Date 2023/8/21
 * @Description
 */
public class DataFileParser {

    public static final String UTF8 = "utf-8";

    final private File sourceFile;

    /**
     * @param sourceFile
     */
    public DataFileParser(File sourceFile) {
        this.sourceFile = sourceFile;
    }

    /**
     * @return
     */
    public File getSourceFile() {
        return sourceFile;
    }

    /**
     * 此方法性能较低
     *
     * @return
     * @see #parse()
     */
    public int getRowsCount() {
        return parse().size();
    }

    /**
     * @return
     */
    public List<Cell[]> parse() {
        return parse(Integer.MAX_VALUE);
    }

    /**
     * @param maxRows
     * @return
     */
    public List<Cell[]> parse(int maxRows) {
        return ExcelHelper.readExcel(this.sourceFile, maxRows, true);
    }
}
