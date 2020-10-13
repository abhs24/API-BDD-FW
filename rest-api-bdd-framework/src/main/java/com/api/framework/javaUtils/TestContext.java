package com.api.framework.javaUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.httpUtils.RestHttpResponseHolder;
import com.api.framework.test.stepDefs.RestApiStepDefinitions;

public class TestContext {

	private static ThreadLocal<RestApiStepDefinitions> restApiStepDefinitions = new ThreadLocal<>();
	private static TestExecutionDataHolder testExecutionDataHolder = new TestExecutionDataHolder();
	private static final Logger logger = LoggerFactory.getLogger(TestContext.class);
	private static ThreadLocal<RestHttpResponseHolder> restHttpResponseHolder = new ThreadLocal<RestHttpResponseHolder>();

	public static RestApiStepDefinitions getRestApiStepDefinitionsInstance() {
		return restApiStepDefinitions.get();
	}
	
	public static RestApiStepDefinitions setRestApiStepDefinitionsInstance(RestApiStepDefinitions inputRestApiStepDefinitions) {
		restApiStepDefinitions.set(inputRestApiStepDefinitions);
		return restApiStepDefinitions.get();
	}
	 
	public static TestExecutionDataHolder getTestExecutionDataHolder() {
		return testExecutionDataHolder;
	}
	
	public static Logger getLogger() {
		return logger;
	}
	
	public static ThreadLocal<RestApiStepDefinitions> getRestApiStepDefinitions() {
		return restApiStepDefinitions;
	}
	
	public static RestHttpResponseHolder getRestHttpResponseHolder() {
		return restHttpResponseHolder.get();
	}
	
	public static void setRestHttpResponseHolder(RestHttpResponseHolder restHttpResponseHolderInput) {
		restHttpResponseHolder.set(restHttpResponseHolderInput);
	}

}
