package com.api.framework.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;
import com.api.framework.common.DBUtils;
import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.listeners.ApiTestListener;
import com.api.framework.qTest.QTestIntegration;
import com.api.framework.reporting.ExtentReportTestFactory;

import io.cucumber.testng.TestNGCucumberRunner;

@Listeners(ApiTestListener.class)
public class BaseRunner {

	private static final Logger logger = LoggerFactory.getLogger(BaseRunner.class);
	public TestNGCucumberRunner cucumberRunner;

	@Parameters({ "featureFilePath", "glueCodePackageName", "tagsToExecute" })
	@BeforeSuite
	public void beforeSuite(String featureFilePath, String glueCodePackageName, String tagsToExecute) {

		PropertyHolder.loadTestSuiteConfigProperties();
		String environment = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		PropertyHolder.loadEnvironmentConfigProperties(environment.trim());

		try {
			if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("qTest.integration.required") != null
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("qTest.integration.required")
							.equalsIgnoreCase("yes")) {
				TestContext.setQTestDataHolder();
				TestContext.getQTestDataHolder()
						.setTestCasesModuleId(PropertyHolder.testSuiteConfigurationsProperties.getProperty("ModuleId"));
				QTestIntegration.getAllTestCasesUsingModuleId(TestContext.getQTestDataHolder().getTestCasesModuleId());

			} else
				logger.info(
						"QTest Integration set to false or 'qTest.integration.required' property is missing in 'test-suite-config.properties' file");

		} catch (Exception e) {
			logger.error(
					"Please check 'QTestServerURL' Properties are configured correctly in 'qtest-configuration.properties' file");
		}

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
		// ReportUtils.generateExecutionStatistics(testContext);
		// ExtentReportTestFactory.addTestExecutionDataHolderToMap(testExecutionDataHolder.getTestCaseID(),
		// testExecutionDataHolder);
		ExtentReportTestFactory.flushReport();
		try {
			if(PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required") != null
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required").equalsIgnoreCase("yes")) 
			{
				DBUtils.printDbPoolStatus();
				DBUtils.closePool();
			}
			else 
			{
				logger.info("'database.testing.required' flag is set to 'no' or missing or is invalid in 'test-suite-config.properties' file. If you want to perform database testing, please set 'database.testing.required' property as 'yes'.");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
