package com.api.framework.reporting;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;

import com.api.framework.common.PropertyHolder;

public class ReportUtils {

	private static final Logger logger = LoggerFactory.getLogger(ReportUtils.class);

	static int totalTests = 0;
	static int passTest = 0;
	static int failTest = 0;
	static int skipTest = 0;
	static String testStartTime = "";
	static String testEndTime = "";
	static String date = "";
	static String featureName = "";
	static String testName = "";
	static String[][] table;

	public static void generateExecutionStatistics(ITestContext testContext) {
		String resultFilePath = null;
		String folderName = null;

		try {
			ISuite suite = testContext.getSuite();
			Map<String, ISuiteResult> tests = suite.getResults();
			for (Entry<String, ISuiteResult> entry : tests.entrySet()) {
				ISuiteResult iSuiteResult = entry.getValue();
				failTest = iSuiteResult.getTestContext().getFailedTests().size();
				passTest = iSuiteResult.getTestContext().getPassedTests().size();
				skipTest = iSuiteResult.getTestContext().getSkippedTests().size();
				totalTests = passTest + failTest + skipTest;
				Date startDate = iSuiteResult.getTestContext().getStartDate();
				Date endDate = iSuiteResult.getTestContext().getEndDate();
				testStartTime = startDate.toString().split(" ")[3];
				testEndTime = endDate.toString().split(" ")[3];
				long startTime = startDate.getTime();
				long endTime = endDate.getTime();
				long executionTime = (endTime - startTime) / 1000;
				String TestExecutionTime = String.format("%02d:%02d:%02d", executionTime / 3600,
						(executionTime % 3600) / 60, executionTime % 60);
				date = String.valueOf(iSuiteResult.getTestContext().getStartDate());
				PrintWriter pw = null;

				if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("basefolder.name")
						&& !PropertyHolder.testSuiteConfigurationsProperties.getProperty("basefolder.name").isEmpty()) {
					String filePath = PropertyHolder.testSuiteConfigurationsProperties.getProperty("basefolder.name");
					if (filePath != null && !filePath.isEmpty()) {
						if (filePath.contains("/") || filePath.contains("\\")) {
							String[] folderNameArray = null;
							if (filePath.contains("\\")) {
								filePath = filePath.replace("\\", "/");
							}
							folderNameArray = filePath.split("/");
							folderName = folderNameArray[0] + File.separator + "test_execution_summary.html";
							resultFilePath = System.getProperty("user.dir") + File.separator + folderNameArray[0]
									+ File.separator;
						} else {
							folderName = filePath + File.separator + "test_execution_summary.html";
							resultFilePath = System.getProperty("user.dir") + filePath + File.separator;
						}
						pw = new PrintWriter(new FileWriter(folderName));
					}

				} else {
					pw = new PrintWriter(new FileWriter("test_execution_summary.html"));
					resultFilePath = System.getProperty("user.dir") + File.separator;
				}

				pw.println(
						"<h1 style=\"font-size:30px;color:#0F0F0F;text-align: center\"> Test Execution Summary Report </h1> <TABLE BORDER align=\"center\"><TR><TH style=\" text-align:center;background-color:#d4d4d4;\"> Test Case Execution Metric <TH style=\" text-align:center;background-color:#d4d4d4;\"> Test Execution Result </TR>");
				pw.println("<TR><TD style=\"color:black; text-align:center;\">" + "Date"
						+ "<TD style=\"color:black; text-align:center;\">" + String.valueOf(date));
				pw.println("<TR><TD style=\"color:green; text-align:center;\">" + "Passed"
						+ "<TD style=\"color:green; text-align:center;\">" + String.valueOf(passTest));
				pw.println("<TR><TD style=\"color:red; text-align:center;\">" + "Failed"
						+ "<TD style=\"color:red; text-align:center;\">" + String.valueOf(failTest));
				pw.println("<TR><TD style=\"color:orange;text-align:center;\">" + "Skip"
						+ "<TD style=\"color:orange; text-align:center;\">" + String.valueOf(skipTest));
				pw.println("<TR><TD style=\"color:blue; text-align:center;\">" + "Total"
						+ "<TD style=\"color:blue; text-align:center;\">" + String.valueOf(totalTests));
				pw.println("<TR><TD style=\" color:black; text-align:center;\">" + "Start Time"
						+ "<TD style=\" text-align:center;\">" + String.valueOf(testStartTime));
				pw.println("<TR><TD style=\"color:black; text-align:center;\">" + "End Time"
						+ "<TD style=\" text-align:center;\">" + String.valueOf(testEndTime));
				pw.println("<TR><TD style=\"color:black; text-align:center;\">" + "Test Execution Time"
						+ "<TD style=\" text-align:center;\">" + String.valueOf(TestExecutionTime));
				String environmentName = PropertyHolder.testSuiteConfigurationsProperties
						.getProperty("environment.name").toString();
				pw.println("<TR><TD style=\"color:black; text-align:center;\">" + "Test Environment Name "
						+ "<TD style=\"color:blue;text-align:center;\">" + String.valueOf(environmentName));

				pw.println("<TR><TD style=\"color:black; text-align:center;\">" + "Detail Report"
						+ "<TD style=\" text-align:center;\">" + "<a href=" + resultFilePath + ">Extent Report Link</a>"
						+ "</TD></TR>");

				pw.println("</TABLE>");
				pw.close();
				table = new String[][] {
						{ "Total Tests Count", "Pass Test Count", "Failed Test Count", "Skipped Test Count",
								"Test Start Time", "Test End Time", "Test Execution Time", "Date", "Environment Name" },
						{ String.valueOf(totalTests), String.valueOf(passTest), String.valueOf(failTest),
								String.valueOf(skipTest), testStartTime, testEndTime, TestExecutionTime,
								String.valueOf(date), String.valueOf(environmentName) } };

				createExecutionStatsTable(table);
			}
		} catch (ArithmeticException e) {
			logger.error(
					"***** ALERT !!! There are no scenarios to execute. Please make sure to provide atleast one scenario for execution");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static void createExecutionStatsTable(String[][] table) {

		boolean leftJustifiedRows = false;
		Map<Integer, Integer> columnLengths = new HashMap<>();
		Arrays.stream(table).forEach(a -> Stream.iterate(0, (i -> i < a.length), (i -> ++i)).forEach(i -> {
			if (columnLengths.get(i) == null) {
				columnLengths.put(i, 0);
			}
			if (columnLengths.get(i) < a[i].length()) {
				columnLengths.put(i, a[i].length());
			}
		}));

		// Prepare format String
		final StringBuilder formatString = new StringBuilder("");
		String flag = leftJustifiedRows ? "-" : "";
		columnLengths.entrySet().stream().forEach(e -> formatString.append("| %" + flag + e.getValue() + "s "));
		formatString.append("|\n");

		// Prepare line for top, bottom & below header row.
		String line = columnLengths.entrySet().stream().reduce("", (ln, b) -> {
			String templn = "+-";
			templn = templn + Stream.iterate(0, (i -> i < b.getValue()), (i -> ++i)).reduce("", (ln1, b1) -> ln1 + "-",
					(a1, b1) -> a1 + b1);
			templn = templn + "-";
			return ln + templn;
		}, (a, b) -> a + b);
		line = line + "+\n";
		System.out.println("+++++ Test Execution Summary +++++");

		// Print table
		System.out.print(line);
		Arrays.stream(table).limit(1).forEach(a -> System.out.printf(formatString.toString(), a));
		System.out.print(line);

		Stream.iterate(1, (i -> i < table.length), (i -> ++i))
				.forEach(a -> System.out.printf(formatString.toString(), table[a]));
		System.out.print(line);
	}
}
