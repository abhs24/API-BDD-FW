package com.api.framework.reporting;

import com.api.framework.common.TestExecutionDataHolder;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import com.aventstack.extentreports.markuputils.Markup;

public class ExtentLogger {

	public static void info(String message) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.INFO, "[INFO] : " + message);
		TestExecutionDataHolder.setTestStepsResultLogs("[INFO]" + "	" + message);
	}

	public static void pass(String message) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.PASS, "[PASS] : " + message);
		TestExecutionDataHolder.setTestStepsResultLogs("[PASS] : " + message);
	}

	public static void error(String message) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, "[ERROR] : " + message);
		TestExecutionDataHolder.setTestStepsResultLogs("[ERROR]" + message);
	}

	public static void error(Throwable thorowable) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, thorowable);
	}

	public static void fail(String message) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, "[FAIL] : " + message);
		TestExecutionDataHolder.setTestStepsResultLogs("[FAIL] : " + message);
	}

	public static void fail(Throwable thorowable) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.FAIL, thorowable);
	}

	public static void info(Markup createCodeBlock) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.INFO, createCodeBlock.getMarkup());
		TestExecutionDataHolder.setTestStepsResultLogs(createCodeBlock.getMarkup());
	}
	
	public static void assignCategory(String category) {
		ExtentCucumberAdapter.getCurrentStep().assignCategory(category);
	}

	public static void warning(String message) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.WARNING, "[WARNING] : " + message);
		TestExecutionDataHolder.setTestStepsResultLogs("[WARNING]" + "	" + message);
	}
	
	public static void warning(Throwable thorowable) {
		ExtentCucumberAdapter.getCurrentStep().log(Status.WARNING, thorowable);
	}

	public static ExtentTest get() {
		return ExtentReportTestFactory.getTest();
	}
}
