package com.api.framework.reporting;

import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.Markup;

public class ExtentLogger {

	public static void info(String message) {
		ExtentReportTestFactory.getTest().log(Status.INFO, message);
	}

	public static void pass(String message) {
		ExtentReportTestFactory.getTest().pass(message);
	}

	public static void error(String message) {
		ExtentReportTestFactory.getTest().error(message);
	}

	public static void error(Throwable thorowable) {
		ExtentReportTestFactory.getTest().error(thorowable);
	}

	public static void fail(String message) {
		ExtentReportTestFactory.getTest().fail(message);
	}

	public static void fail(Throwable thorowable) {
		ExtentReportTestFactory.getTest().fail(thorowable);
	}

	public static void info(Markup createCodeBlock) {
		// TODO Auto-generated method stub
		ExtentReportTestFactory.getTest().log(Status.INFO, createCodeBlock);
	}
	
	public static void assignCategory(String category) {
		ExtentReportTestFactory.getTest().assignCategory(category);
	}

	public static void warning(String message) {
		ExtentReportTestFactory.getTest().warning(message);
	}
	
	public static void warning(Throwable thorowable) {
		ExtentReportTestFactory.getTest().warning(thorowable);
	}

}
