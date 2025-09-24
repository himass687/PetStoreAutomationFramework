package api.utilities;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class XLUtilities {

	public FileInputStream fi;
	public FileOutputStream fo;

	public Workbook workbook;
	public Sheet sheet;
	public Row row;
	public Cell cell;
	public String path;

	public XLUtilities(String path) {
		this.path = path;
	}

	public int getRowCount(String sheetName) throws IOException {

		fi = new FileInputStream(path);
		workbook = new XSSFWorkbook(fi);
		sheet = workbook.getSheet(sheetName);
		int rowCount = sheet.getLastRowNum();

		workbook.close();
		fi.close();
		return rowCount;

	}

	public int getCellCount(String sheetName, int rownum) throws IOException {

		fi = new FileInputStream(path);
		workbook = new XSSFWorkbook(fi);
		sheet = workbook.getSheet(sheetName);
		row = sheet.getRow(rownum);
		int cellCount = row.getLastCellNum();

		workbook.close();
		fi.close();
		return cellCount;

	}
	
	public String getCellData(String sheetName, int rownum, int colnum) throws IOException {

	    fi = new FileInputStream(path);
	    workbook = new XSSFWorkbook(fi);
	    sheet = workbook.getSheet(sheetName);
	    row = sheet.getRow(rownum);
	    cell = row.getCell(colnum);

	    String data;
	    try {
	        // This handles string, numeric, boolean, date cells, etc.
	        DataFormatter formatter = new DataFormatter();
	        data = formatter.formatCellValue(cell);
	    } catch (Exception e) {
	        data = "";  // if cell is blank/null
	    }

	    workbook.close();
	    fi.close();
	    return data;
	}

	
}
