package com.api.framework.reporting;

import com.api.framework.common.TestExecutionDataHolder;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.Markup;

public class ExtentLogger {

	public static void info(String message) {
//		ExtentReportTestFactory.getTest().log(Status.INFO, message);
		TestExecutionDataHolder.setTestStepsResultLogs("[INFO]"+"	" +message);
	}

	public static void pass(String message) {
//		ExtentReportTestFactory.getTest().pass(message);
		TestExecutionDataHolder.setTestStepsResultLogs(message);
	}

	public static void error(String message) {
//		ExtentReportTestFactory.getTest().error(message);
		TestExecutionDataHolder.setTestStepsResultLogs("[ERROR]"+"	" +message);
	}

	public static void error(Throwable thorowable) {
//		ExtentReportTestFactory.getTest().error(thorowable);
	}

	public static void fail(String message) {
		//ExtentReportTestFactory.getTest().fail(message);
		TestExecutionDataHolder.setTestStepsResultLogs(message);
	}

	public static void fail(Throwable thorowable) {
//		ExtentReportTestFactory.getTest().fail(thorowable);
	}

	public static void info(Markup createCodeBlock) {
//		ExtentReportTestFactory.getTest().log(Status.INFO, createCodeBlock);
		TestExecutionDataHolder.setTestStepsResultLogs(createCodeBlock.getMarkup());
	}
	
	public static void assignCategory(String category) {
//		ExtentReportTestFactory.getTest().assignCategory(category);
	}

	public static void warning(String message) {
		////ExtentReportTestFactory.getTest().warning(message);
		TestExecutionDataHolder.setTestStepsResultLogs("[WARNING]"+"	" +message);
	}
	
	public static void warning(Throwable thorowable) {
		//ExtentReportTestFactory.getTest().warning(thorowable);
	}

	public static ExtentTest get() {
		return ExtentReportTestFactory.getTest();
	}
}
