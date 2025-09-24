package api.utilities;

import java.io.IOException;

import org.testng.annotations.DataProvider;

public class DataProviders {

	String path = System.getProperty("user.dir") + "//testData//UserData.xlsx";
	XLUtilities x1 = new XLUtilities(path);

	@DataProvider(name = "Data")
	public String[][] getAllData() throws IOException {

		int rownum = x1.getRowCount("Sheet1");
		int colCount = x1.getCellCount("Sheet1", 1);// int colCount= x1.getCellCount("Sheet1", rownum);

		String apidata[][] = new String[rownum][colCount];

		for (int i = 1; i <= rownum; i++) {

			for (int j = 0; j < colCount; j++) {

				apidata[i - 1][j] = x1.getCellData("Sheet1", i, j);

			}
		}

		return apidata;

	}

	@DataProvider(name = "UserNames")
	public String[] getUserNames() throws IOException {

		int rownum = x1.getRowCount("Sheet1");

		String apidata[] = new String[rownum];

		for (int i = 1; i <= rownum; i++) {

			apidata[i - 1] = x1.getCellData("Sheet1", i, 1);

		}

		return apidata;

	}

}
