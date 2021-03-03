package com.api.framework.reporting;

import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;

import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;

import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;

public class ReportUtils {
	

	public static void generateExecutionStatistics(ITestContext testContext)
	{
		try {
			ISuite suite = testContext.getSuite();
			Map<String, ISuiteResult> tests = suite.getResults();
			int totalTests = 0;
			int passTest = 0;
			int failTest = 0;
			int skipTest = 0;
			String testStartTime = "";
			String testEndTime = "";
			double passPercentage = 0.0;
			double failPercentage = 0.0;
			double skipPercentage =0.0;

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
				passPercentage = (passTest/totalTests)*100;
				failPercentage = (failTest/totalTests)*100;
				skipPercentage = (skipTest/totalTests)*100;
				
			}

			String[][] data = {
					{ "Total Tests Count ", "Pass Test Count", "Failed Test Count", "Skipped Test Count", "Pass Test %", "Fail Test %", "Skip Test %" ,"Test Start Time","Test End Time" },
					{ String.valueOf(totalTests), String.valueOf(passTest), String.valueOf(failTest), String.valueOf(skipTest), String.valueOf(passPercentage), String.valueOf(failPercentage), String.valueOf(skipPercentage), testStartTime, testEndTime } };
			Markup m = MarkupHelper.createTable(data);
			
			ExtentReportTestFactory.createNewTest("Test Execution Statistics", "Summary Report");
			ExtentReportTestFactory.getTest().log(Status.INFO, m);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
}
