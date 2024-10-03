package com.api.framework.runner;
import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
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
import com.api.framework.javaUtils.UtilityFunctions;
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
		
		if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.allure.reporting") != null
				&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.allure.reporting")
						.equalsIgnoreCase("yes")) {
			try {
				File directory = new File(System.getProperty("user.dir") + File.separator + "allure-results");
				if (directory.exists()) {
					FileUtils.deleteDirectory(directory);
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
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
		
		try {
			if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.allure.reporting") != null
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.allure.reporting")
							.equalsIgnoreCase("yes")) {
				ProcessBuilder builder;
				String command = "allure generate --single-file allure-results --clean";
				if (UtilityFunctions.getOSName().equalsIgnoreCase("windows"))
					builder = new ProcessBuilder("cmd.exe", "/c", command);
				else
					builder = new ProcessBuilder("/opt/homebrew/bin/allure", "generate", "--single-file",
							"allure-results", "--clean");
				builder.inheritIO();
				Process process = builder.start();
				int exitCode = process.waitFor();

				if (exitCode == 0) {
					// System.out.println("Command Executed Successfully.");
				} else {
					System.err.println("Failed to Execute Allure Command. Exit code : " + exitCode);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
