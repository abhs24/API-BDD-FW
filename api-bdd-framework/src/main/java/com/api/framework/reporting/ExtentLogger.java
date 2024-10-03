package com.api.framework.reporting;

import com.api.framework.common.PropertyHolder;
import com.api.framework.common.TestExecutionDataHolder;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import com.aventstack.extentreports.markuputils.Markup;

public class ExtentLogger {
	
	static boolean isAllureReportingDisabled = false;
	
	static {

		isAllureReportingDisabled = (null == PropertyHolder.testSuiteConfigurationsProperties
				.getProperty("enable.allure.reporting")
				|| PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.allure.reporting")
						.equalsIgnoreCase("no"));
	}

	public static void info(String message) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.INFO, "[INFO] : " + message);
		}
		TestExecutionDataHolder.setTestStepsResultLogs("[INFO]" + "	" + message);
	}

	public static void pass(String message) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.PASS, "[PASS] : " + message);
		}
		TestExecutionDataHolder.setTestStepsResultLogs("[PASS] : " + message);
	}

	public static void error(String message) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, "[ERROR] : " + message);
		}
		TestExecutionDataHolder.setTestStepsResultLogs("[ERROR]" + message);
	}

	public static void error(Throwable thorowable) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, thorowable);
		}
	}

	public static void fail(String message) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, "[FAIL] : " + message);
		}
		TestExecutionDataHolder.setTestStepsResultLogs("[FAIL] : " + message);
	}

	public static void fail(Throwable thorowable) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, thorowable);
		}
	}

	public static void info(Markup createCodeBlock) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.INFO, createCodeBlock.getMarkup());
		}
		TestExecutionDataHolder.setTestStepsResultLogs(createCodeBlock.getMarkup());
	}
	
	public static void assignCategory(String category) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().assignCategory(category);
		}
	}

	public static void warning(String message) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.WARNING, "[WARNING] : " + message);
		}
		TestExecutionDataHolder.setTestStepsResultLogs("[WARNING]" + "	" + message);
	}
	
	public static void warning(Throwable thorowable) {
		if (isAllureReportingDisabled) {
			ExtentCucumberAdapter.getCurrentStep().log(Status.WARNING, thorowable);
		}
	}

	public static ExtentTest get() {
		return ExtentReportTestFactory.getTest();
	}
}
