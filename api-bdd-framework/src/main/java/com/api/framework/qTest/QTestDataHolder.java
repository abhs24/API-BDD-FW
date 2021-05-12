package com.api.framework.qTest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.reporting.ExtentLogger;

public class QTestDataHolder {
	private String testId;
	private String executionCycleModule_Names;
	private String testStatus;
	private String testExecutionStartTime;
	private String testExecutionEndtime;
	private String testName;
	private String automationContent;
	private String attachmentPath;
	private String testExecCycleId;
	private String testCasesModuleId;
	private String projectId;
	private boolean qTestIntegrationStatus;
	private boolean testDetailsAvailable;
	private String screenshotPath;
	private String actualTestResult;

	private static final Logger logger = LoggerFactory.getLogger(QTestDataHolder.class);
	
	public synchronized String getTestCasesModuleId() {
		return testCasesModuleId;
	}

	public synchronized void setTestCasesModuleId(String testCasesModuleId) {
		this.testCasesModuleId = testCasesModuleId;
	}

	public synchronized String getTestStatus() {
		return testStatus;
	}

	public synchronized void setTestStatus(String testStatus) {
		this.testStatus = testStatus;
	}

	public synchronized String getTestExecutionStartTime() {
		return testExecutionStartTime;
	}

	public synchronized void setTestExecutionStartTime(String testExecutionStartTime) {
		this.testExecutionStartTime = testExecutionStartTime;
	}

	public synchronized String getTestExecutionEndtime() {
		return testExecutionEndtime;
	}

	public synchronized void setTestExecutionEndtime(String testExecutionEndtime) {
		this.testExecutionEndtime = testExecutionEndtime;
	}

	public synchronized String getTestName() {
		return testName;
	}

	public synchronized void setTestName(String testName) {
		this.testName = testName;
	}

	public synchronized String getAutomationContent() {
		return automationContent;
	}

	public synchronized void setAutomationContent(String automationContent) {
		this.automationContent = automationContent;
	}

	public synchronized String getAttachmentPath() {
		return attachmentPath;
	}

	public synchronized void setAttachmentPath(String attachmentPath) {
		this.attachmentPath = attachmentPath;
	}

	public synchronized String getTestExecCycleId() {
		return testExecCycleId;
	}

	public synchronized void setTestExecCycleId(String testExecCycleId) {
		this.testExecCycleId = testExecCycleId;
	}

	public synchronized String getTestId() {
		return testId;
	}

	public synchronized void setTestId(String testId) {
		this.testId = testId;
		if(null != TestContext.automationContentMap.get(testId))
			setAutomationContent(TestContext.automationContentMap.get(testId));
		else
			logger.error("!!!!! Test case id not found on QTest server, please verify test case ID and/or the module ID");
	}

	public synchronized void setExecutionModuleName(String moduleName) {
		this.executionCycleModule_Names = configureModelName(moduleName);
	}

	public synchronized String geteExecutionModuleName() {
		return executionCycleModule_Names;
	}

	private static String configureModelName(String moduleName) {
		String[] moduleList = moduleName.split("->");
		String module = "";
		for (int i = 0; i < moduleList.length; i++) {
			if (i == 0)
				module = moduleList[i];
			else
				module = module + ", " + moduleList[i];

		}
		return module;

	}

	public synchronized String getProjectId() {
		return projectId;
	}

	public synchronized void setProjectId(String projectId) {
		this.projectId = projectId;
	}
	
	public synchronized void setTestIdAndModuleName(String testId, String moduleName) {
		if(getQTestIntegrationStatus())
		{
			setTestId(testId);
			setExecutionModuleName(moduleName);
		}
	}

	public synchronized boolean getQTestIntegrationStatus() {
		return qTestIntegrationStatus;
	}

	public synchronized void setQTestIntegrationStatus() {
		if(null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("qTest.integration.required")
				&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("qTest.integration.required")
						.equalsIgnoreCase("yes"))
			this.qTestIntegrationStatus = true;
		else
			this.qTestIntegrationStatus = false;
	}
	
	public synchronized void setQTestIntegrationStatus(boolean status) {
			this.qTestIntegrationStatus = status;
	}

	public synchronized boolean isTestDetailsAvailable() {
		return this.testDetailsAvailable;
	}

	public synchronized void setTestDetailsAvailable(boolean testDetailsAvailable) {
		this.testDetailsAvailable = testDetailsAvailable;
	}


	public synchronized String getScreenshotPath() {
		ExtentLogger.info("Get Screenshot Path :" + screenshotPath);
		return screenshotPath;
	}

	public synchronized void setScreenshotPath(String screenshotPath) {
		ExtentLogger.info("Set Screenshot Path :" + screenshotPath);
		this.screenshotPath = screenshotPath;
	}

	public synchronized String getActualTestResult() {
		return actualTestResult;
	}

	public synchronized void setActualTestResult(String actualResult) {
		this.actualTestResult = actualResult;
	}
}
