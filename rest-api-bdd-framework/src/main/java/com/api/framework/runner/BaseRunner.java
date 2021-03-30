package com.api.framework.runner;

import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.listeners.ApiTestListener;
import com.api.framework.reporting.ExtentReportTestFactory;
import com.api.framework.reporting.ReportUtils;

import io.cucumber.testng.TestNGCucumberRunner;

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

		System.out.println("********* tagsInclude command ::" + tagsToBeIncludedCommandOption);

		String glueCodePackagesToBeIncluded = null != glueCodePackageName && glueCodePackageName.trim() != ""
				? glueCodePackageName.replaceAll(",", " --glue ")
				: "";
		System.out.println("********* glue packages in command ::--glue " + glueCodePackagesToBeIncluded);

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
		ReportUtils.generateExecutionStatistics(testContext);
		// ExtentReportTestFactory.addTestExecutionDataHolderToMap(testExecutionDataHolder.getTestCaseID(),
		// testExecutionDataHolder);
		ExtentReportTestFactory.flushReport();
	}

}
