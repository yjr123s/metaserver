package cn.granitech.business.extend.excel;

import cn.granitech.exception.ServiceException;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.*;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @Author Kan XiangGui
 * @Date 2023/8/17
 * @Description
 */
public class ExcelReader implements Iterator<Cell[]>, Closeable {

    private Workbook workbook;
    private Sheet sheet;

    protected int rowCount = 0;
    protected int rowIndex = 0;

    protected ExcelReader() {
    }

    /**
     * @param excel
     */
    public ExcelReader(File excel) {
        try {
            workbook = new HSSFWorkbook(POIFSFileSystem.create(excel));
        } catch (IOException e) {
            close();
            throw new ServiceException(e);
        }
        sheetAt(0);
    }

    /**
     * 获取所有 SHEET 名称
     *
     * @return
     */
    public String[] getSheetNames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            names.add(workbook.getSheetName(i));
        }
        return names.toArray(new String[0]);
    }

    /**
     * 定位 SHEET
     *
     * @param index
     */
    public void sheetAt(int index) {
        if (index > workbook.getNumberOfSheets()) {
            throw new ServiceException("无效SHEET位置: %s: ", String.valueOf(index));
        }

        sheet = workbook.getSheetAt(index);
        rowCount = sheet.getPhysicalNumberOfRows();
        rowIndex = 0;
    }

    /**
     * 总计行数
     *
     * @return
     */
    public int getRowCount() {
        return rowCount;
    }

    /**
     * 当前行号
     *
     * @return
     */
    public int getRowIndex() {
        return rowIndex;
    }

    @Override
    public boolean hasNext() {
        return getRowIndex() < getRowCount();
    }

    @Override
    public Cell[] next() {
        List<Cell> rowValues = new ArrayList<>();
        Row row = sheet.getRow(rowIndex++);
        for (int i = 0; i < row.getPhysicalNumberOfCells(); i++) {
            org.apache.poi.ss.usermodel.Cell cell = row.getCell(i);
            rowValues.add(readCell(cell));
        }
        return rowValues.toArray(new Cell[0]);
    }

    /**
     * 读单元格
     *
     * @param cell
     * @return
     */
    private Cell readCell(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) {
            return Cell.NULL;
        }

        CellType type = cell.getCellTypeEnum();
        if (type == CellType.BOOLEAN) {
            return new Cell(cell.getBooleanCellValue());
        } else if (type == CellType.NUMERIC || type == CellType.FORMULA) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return new Cell(cell.getDateCellValue());
            } else {
                return new Cell(cell.getNumericCellValue());
            }
        } else if (type == CellType.STRING) {
            return trimToStringCell(cell.getStringCellValue());
        } else {
            return Cell.NULL;
        }
    }

    /**
     * @param cellText
     * @return
     */
    protected Cell trimToStringCell(String cellText) {
        if (cellText == null) {
            return Cell.NULL;
        } else {
            cellText = cellText.trim();
            return new Cell(cellText);
        }
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void close() {
        ExcelReaderFactory.close(workbook);
    }
}