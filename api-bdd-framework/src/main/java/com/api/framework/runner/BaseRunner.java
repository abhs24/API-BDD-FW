package com.api.framework.runner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.api.framework.common.DBUtils;
import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.listeners.ApiTestListener;
import com.api.framework.qTest.QTestIntegration;
import com.api.framework.reporting.ExtentReportTestFactory;
import com.api.framework.reporting.ReportUtils;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import io.cucumber.testng.TestNGCucumberRunner;
import com.rally.utils.RallyIntegration;

@Listeners(ApiTestListener.class)
public class BaseRunner extends AbstractTestNGCucumberTests{

	private static final Logger logger = LoggerFactory.getLogger(BaseRunner.class);
	public TestNGCucumberRunner cucumberRunner;

	@BeforeSuite
	public void beforeSuite() {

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
		
		//rally integration
		try {
			if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("rally.integration.required") != null
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("rally.integration.required")
					.equalsIgnoreCase("yes")) {
				RallyIntegration rallyIntegration = new RallyIntegration(
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("Rally_token"),
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("RallyServerURL"),
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("ApplicationName"));
				rallyIntegration.setUp();
			} else
				logger.info(
						"Rally Integration set to false or 'rally.integration.required' property is missing in 'test-suite-config.properties' file");

		} catch (Exception e) {
			logger.error(
					"Please check 'RallyServerURL' Properties are configured correctly in 'rally-configuration.properties' file");
		}

	}


	@Test(groups = "cucumber", description = "Runs Cucumber Scenarios", dataProvider = "scenarios")
	public void runScenario(PickleWrapper pickleWrapper, FeatureWrapper featureWrapper) {
		
		super.runScenario(pickleWrapper, featureWrapper);
	}
	

	@AfterSuite
	public void afterSuite(ITestContext testContext) {
		 ReportUtils.generateExecutionStatistics(testContext);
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
			e.printStackTrace();
		}
	}

}
