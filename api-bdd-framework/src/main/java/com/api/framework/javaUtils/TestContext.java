package com.api.framework.javaUtils;


import java.util.HashMap;

import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;

import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.httpUtils.RestHttpResponseHolder;
import com.api.framework.qTest.QTestDataHolder;
import com.api.framework.test.stepDefs.RestApiStepDefinitions;

public class TestContext {

	private static ThreadLocal<RestApiStepDefinitions> restApiStepDefinitions = new ThreadLocal<>();
	private static TestExecutionDataHolder testExecutionDataHolder = new TestExecutionDataHolder();
	private static ThreadLocal<RestHttpResponseHolder> restHttpResponseHolder = new ThreadLocal<RestHttpResponseHolder>();
	private static ThreadLocal<QTestDataHolder> qTestDataHolder = new ThreadLocal<QTestDataHolder>();
	public static HashMap<String, String> automationContentMap = new HashMap<String, String>();
	private static CredentialsProvider credsProvider = new BasicCredentialsProvider();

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
	
	public static ThreadLocal<RestApiStepDefinitions> getRestApiStepDefinitions() {
		return restApiStepDefinitions;
	}
	
	public static RestHttpResponseHolder getRestHttpResponseHolder() {
		return restHttpResponseHolder.get();
	}
	
	public static void setRestHttpResponseHolder(RestHttpResponseHolder restHttpResponseHolderInput) {
		restHttpResponseHolder.set(restHttpResponseHolderInput);
	}
	
	public synchronized static void setQTestDataHolder() {
		qTestDataHolder.set(new QTestDataHolder());
		qTestDataHolder.get().setQTestIntegrationStatus();
	}

	public synchronized static QTestDataHolder getQTestDataHolder() {
		return qTestDataHolder.get();
	}

	public static CredentialsProvider getCredsProvider() {
		return credsProvider;
	}

	public static void setCredsProvider(CredentialsProvider credsProvider) {
		TestContext.credsProvider = credsProvider;
	}

}
