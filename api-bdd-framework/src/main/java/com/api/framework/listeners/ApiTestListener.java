package com.api.framework.listeners;

import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.asserts.SoftAssert;

import com.api.framework.common.PropertyHolder;
import com.api.framework.common.RuntimeTestDataHolder;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.httpUtils.RestHttpHandlerObjectFactory;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.message.processor.MessageProcessorFactory;
import com.api.framework.qTest.QTestIntegration;
import com.api.framework.reporting.ExtentLogger;
import com.rally.utils.RallyContext;
import com.rally.utils.RallyIntegration;

public class ApiTestListener implements IInvokedMethodListener {

	private static final Logger logger = LoggerFactory.getLogger(ApiTestListener.class);
	private SoftAssert softAssert;

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * org.testng.IInvokedMethodListener#beforeInvocation(org.testng.IInvokedMethod,
	 * org.testng.ITestResult)
	 */
	@Override
	public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
		if (method.isTestMethod()) {
			MessageProcessorFactory.createInstance();
			RestHttpHandlerObjectFactory.createInstance();
			RuntimeTestDataHolder.setRunTimeTestData(new HashMap<String, String>());
			TestContext.setQTestDataHolder();
			try {
				if (PropertyHolder.testSuiteConfigurationsProperties
						.getProperty("rally.integration.required") != null) {
					RallyContext.setRallyDataHolder();
					RallyContext.getRallyDataHolder().setRallyIntegrationStatus(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("rally.integration.required"));
				}
			} catch (NullPointerException e) {
				logger.info("rally.integration.required flag is not defined, setting this up as FALSE by default");
			}
			softAssert = new SoftAssert();
			TestContext.setSoftAssert(softAssert);

		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * org.testng.IInvokedMethodListener#afterInvocation(org.testng.IInvokedMethod,
	 * org.testng.ITestResult)
	 */
	@Override
	public void afterInvocation(IInvokedMethod method, ITestResult testResult) {

		MessageProcessorFactory.endIMessageProcessorInstance();
		RestHttpHandlerObjectFactory.endInstance();

		TestExecutionDataHolder.setTestResultsMap("TC_ID", TestContext.getTestExecutionDataHolder().getTestCaseID());
		if (method.isTestMethod()) {
			if (testResult.isSuccess() == true)
				ExtentLogger.pass("<font size='3' color='LimeGreen'> <b> Test Case Passed </b></font></color>");
			else {
				ExtentLogger.fail(testResult.getThrowable());
				assignExceptionCategory(testResult.getThrowable());
				String fileName = new Long(System.currentTimeMillis()).toString().replace(".", "").replace(":", "");
				TestContext.getQTestDataHolder().setScreenshotPath("target/" + fileName + ".png");
				TestContext.getQTestDataHolder().setActualTestResult(testResult.getThrowable().getMessage());
				logger.debug("******** Screenshot attached to extent report");
				ExtentLogger.fail("<font size='3' color='Red'> <b> Test Case Failed </b></font></color>");
			}

			if (TestContext.getQTestDataHolder().getQTestIntegrationStatus()) {
				if (TestContext.getQTestDataHolder().getTestId() != null) {
					TestContext.getQTestDataHolder().setTestExecCycleId(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("TestExecCycleId"));
					TestContext.getQTestDataHolder()
							.setTestExecutionStartTime(UtilityFunctions.epochToTime(testResult.getStartMillis()));
					TestContext.getQTestDataHolder()
							.setTestExecutionEndtime(UtilityFunctions.epochToTime(testResult.getEndMillis()));
					if (testResult.isSuccess())
						TestContext.getQTestDataHolder().setTestStatus("PASSED");
					else
						TestContext.getQTestDataHolder().setTestStatus("FAILED");

					QTestIntegration.updateTestResults();
				} else
					logger.info("QTest Integration is enabled but Test case Id is not specified");
			} else
				logger.info("QTest Integration is not enabled!!!");

			try {
				if (RallyContext.getRallyDataHolder().getRallyIntegrationStatus()) {
					if (RallyContext.getRallyDataHolder().getTestId() != null) {
						RallyIntegration.tearDown_BDD(PropertyHolder.testSuiteConfigurationsProperties.getProperty("BuildNumber"), testResult, "");
					}
				}
			} catch (NullPointerException e) {}

			float lExecutionTime = (float) ((testResult.getEndMillis() - testResult.getStartMillis()) / 1000);
			logger.info("Test Execution Time : " + String.format("%.2f", lExecutionTime) + " sec.");
			ExtentLogger.info("Test Execution Time : " + String.format("%.2f", lExecutionTime) + " sec.");

		}

	}

	private void assignExceptionCategory(Throwable t) {
		switch (t.getClass().toString().replace("class", "").replace(" ", "")) {

		case "java.lang.AssertionError":

			ExtentLogger.assignCategory("***Application-Issue***");
			ExtentLogger
					.info("<font size='3' color='Orange'>Test Case Failed due to Application issue!!!</font></color>");
			break;

		case "java.lang.NullPointerException":
			ExtentLogger.assignCategory("***Script-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'>Test Case Failed due to script/environmental issue!!!</font></color>");
			break;

		case "org.dom4j.InvalidXPathException":
			ExtentLogger.assignCategory("***Script-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'> Test case failed due to Xpath related issue !!!</font></color>");
			break;

		case "org.dom4j.DocumentException":
			ExtentLogger.assignCategory("***Script-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'> Test case failed due to XML Req/Res related issue !!!</font></color>");
			break;

		case "java.lang.IllegalArgumentException":
			ExtentLogger.assignCategory("***Script-Issue***");
			break;

		case "org.testng.TestNGException":
			ExtentLogger.assignCategory("***Script-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'> Test case failed due to TestNG related issue !!!</font></color>");
			break;

		case "org.testng.SkipException":
			ExtentLogger.assignCategory("***Script-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'> Test case skipped as there are undefined steps in feature file !!!</font></color>");
			break;

		default:
			ExtentLogger.assignCategory("***Unknown-Issue***");
			ExtentLogger.info(
					"<font size='3' color='Orange'> Test case failed as there is an unknown issue !!!</font></color>");
			break;

		}
	}

}
