package com.api.framework.runner;

import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;

import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;
import com.api.framework.reporting.ExtentReportTestFactory;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;

import io.cucumber.testng.TestNGCucumberRunner;
import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.listeners.ApiTestListener;

@Listeners(ApiTestListener.class)
public class BaseRunner {

	public TestNGCucumberRunner cucumberRunner;

	@Parameters({ "featureFilePath", "glueCodePackageName", "tagsToExecute" })
	@BeforeSuite
	public void beforeSuite(String featureFilePath, String glueCodePackageName, String tagsToExecute) {

		PropertyHolder.loadTestSuiteConfigProperties();
		String environment = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		PropertyHolder.loadEnvironmentConfigProperties(environment.trim());

		String tagsToBeIncludedCommandOption = " --tags \"" + UtilityFunctions.fetchTagsToBeExecuted(tagsToExecute)
				+ "\"";

		System.out.println("********* tagExclue command :" + tagsToBeIncludedCommandOption);

		String glueCodePackagesToBeIncluded = null != glueCodePackageName && glueCodePackageName.trim() != ""
				? glueCodePackageName.replaceAll(",", " --glue ")
				: "";
		System.out.println("*********** glue packages in command :--glue " + glueCodePackagesToBeIncluded);

		System.setProperty("cucumber.options",
				featureFilePath + " --glue " + glueCodePackagesToBeIncluded + " " + tagsToBeIncludedCommandOption);
		cucumberRunner = new TestNGCucumberRunner(this.getClass());

	}

	@AfterClass(alwaysRun = true)
	public void afterClass() {
		cucumberRunner.finish();
	}

	@DataProvider(name = "cucumber-examples-parallel", parallel = true)
	public Object[][] dataProviderParallel() {
		return cucumberRunner.provideScenarios();
	}

	@DataProvider(name = "cucumber-examples-sequential", parallel = false)
	public Object[][] dataProviderSequencrial() {
		return cucumberRunner.provideScenarios();
	}

	@AfterSuite
	public void afterSuite(ITestContext testContext) {
		ISuite suite = testContext.getSuite();
		Map<String, ISuiteResult> tests = suite.getResults();
		int totalTests = 0;
		int passTest = 0;
		int failTest = 0;
		int skipTest = 0;
		String testStartTime = "";
		String testEndTime = "";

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
		}

		String[][] data = {
				{ "Total Tests Count ", "Pass Test Count", "Failed Test Count", "Skipped Test Count", "Test Start Time","Test End Time" },
				{ String.valueOf(totalTests), String.valueOf(passTest), String.valueOf(failTest), String.valueOf(skipTest), testStartTime, testEndTime } };
		Markup m = MarkupHelper.createTable(data);
		ExtentReportTestFactory.createNewTest("Test Execution Statistic", "Summary Report");
		ExtentReportTestFactory.getTest().log(Status.INFO, m);
		// ExtentReportTestFactory.addTestExecutionDataHolderToMap(testExecutionDataHolder.getTestCaseID(),
		// testExecutionDataHolder);
		ExtentReportTestFactory.flushReport();
	}

}
