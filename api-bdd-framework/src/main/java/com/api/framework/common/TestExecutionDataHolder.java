package com.api.framework.common;

import java.util.HashMap;
import java.util.Map;
import com.api.framework.httpUtils.RestHttpResponseHolder;

public class TestExecutionDataHolder {

	private ThreadLocal<String> testCaseID = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseRequestFormat = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseMessageName = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseTemplateRequest = new ThreadLocal<String>();
	private String testCaseModifiedRequest;
	private ThreadLocal<String> testCaseApplicationUrl = new ThreadLocal<String>();
	private RestHttpResponseHolder testCaseResponseHolderObj;
	private Map<String, String> testCaseLevelPropertyMap = new HashMap<String, String>();
	private ThreadLocal<RestHttpResponseHolder> testCaseResponseHolder = new ThreadLocal<RestHttpResponseHolder>();
	private ThreadLocal<String> testCaseHttpResponse = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseAssertionNode = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseAssertionNodeValue = new ThreadLocal<String>();
	private ThreadLocal<String> testCasePreProcessNode = new ThreadLocal<String>();
	private ThreadLocal<String> testCasePreProcessValue = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseHeaderParameter = new ThreadLocal<String>();
	private ThreadLocal<String> testCaseHeaderValue = new ThreadLocal<String>();
	private ThreadLocal<String> testCasePreProcessNodeName = new ThreadLocal<String>();
	private ThreadLocal<String> restService = new ThreadLocal<String>();
	private ThreadLocal<String> endPointURL = new ThreadLocal<String>();
	private ThreadLocal<String> applicationName = new ThreadLocal<String>();
	private HashMap<String, String> headersMap = new HashMap<String, String>();
	private static Map<String, String> testSuiteLevelPropertyMap = new HashMap<String, String>();
	private static ThreadLocal<HashMap<String, String>> queryParamertersMap = ThreadLocal.withInitial(HashMap::new);
	private ThreadLocal<String> attachmentPath = new ThreadLocal<String>();
	private static ThreadLocal<HashMap<String, String>> testCaseResponseMap = ThreadLocal.withInitial(HashMap::new);
	private static ThreadLocal<HashMap<String, String>> testResultsMap = ThreadLocal.withInitial(HashMap::new);
	private static ThreadLocal<String> testStepsResultLogs= new ThreadLocal<String>();
	
	public String getTestCaseID() {
		return testCaseID.get();
	}

	public HashMap<String, String> getHeadersMap() {
		return headersMap;
	}

	public String getEndPointURL() {
		return endPointURL.get();
	}
	
	public String getApplicationName() {
		return applicationName.get();
	}

	public String getRestService() {
		return restService.get();
	}

	public String getTestCaseRequestFormat() {
		return testCaseRequestFormat.get();
	}

	public String getTestCaseMessageName() {
		return testCaseMessageName.get();
	}

	public String getTestCaseTemplateRequest() {
		return testCaseTemplateRequest.get();
	}

	public String getTestCaseModifiedRequest() {
		return testCaseModifiedRequest;
	}

	public String getTestCaseApplicationUrl() {
		return testCaseApplicationUrl.get();
	}

	public RestHttpResponseHolder getTestCaseResponseHolderObj() {
		return testCaseResponseHolderObj;
	}

	public Map<String, String> getTestCaseLevelPropertyMap() {
		return testCaseLevelPropertyMap;
	}

	public RestHttpResponseHolder getTestCaseResponseHolder() {
		return testCaseResponseHolder.get();
	}

	public String getTestCaseHttpResponse() {
		return testCaseHttpResponse.get();
	}

	public String getTestCaseAssertionNode() {
		return testCaseAssertionNode.get();
	}

	public String getTestCaseAssertionNodeValue() {
		return testCaseAssertionNodeValue.get();
	}

	public String getTestCasePreProcessNode() {
		return testCasePreProcessNode.get();
	}

	public String getTestCasePreProcessValue() {
		return testCasePreProcessValue.get();
	}

	public String getTestCaseHeaderParameter() {
		return testCaseHeaderParameter.get();
	}

	public String getTestCaseHeaderValue() {
		return testCaseHeaderValue.get();
	}

	public String getTestCasePreProcessNodeName() {
		return testCasePreProcessNodeName.get();
	}

	public Map<String, String> getTestSuiteLevelPropertyMap() {
		return testSuiteLevelPropertyMap;
	}

	public synchronized String getFileUploadPath() {
		return attachmentPath.get();
	}

	public synchronized static HashMap<String, String> getTestCaseResponseMap() {
		return testCaseResponseMap.get();
	}

	public static HashMap<String, String> getTestResultsMap() {
		return 	testResultsMap.get();
	}
	
	public static String getTestStepsResultLogs() {
		return testStepsResultLogs.get();
	}	

	public void setTestCaseID(String testCaseID) {
		this.testCaseID.set(testCaseID);
	}

	public void setTestCaseRequestFormat(String testCaseRequestFormat) {
		this.testCaseRequestFormat.set(testCaseRequestFormat);
	}

	public void setTestCaseMessageName(String testCaseMessageName) {
		this.testCaseMessageName.set(testCaseMessageName);
	}

	public void setTestCaseTemplateRequest(String testCaseTemplateRequest) {
		this.testCaseTemplateRequest.set(testCaseTemplateRequest);
	}

	public void setTestCaseModifiedRequest(String testCaseModifiedRequest) {
		this.testCaseModifiedRequest = testCaseModifiedRequest;
	}

	public void setTestCaseApplicationUrl(String testCaseApplicationUrl) {
		this.testCaseApplicationUrl.set(testCaseApplicationUrl);
	}

	public void setTestCaseResponseHolderObj(RestHttpResponseHolder testCaseResponseHolderObj) {
		this.testCaseResponseHolderObj = testCaseResponseHolderObj;
	}

	public void setTestCaseLevelPropertyMap(Map<String, String> testCaseLevelPropertyMap) {
		this.testCaseLevelPropertyMap = testCaseLevelPropertyMap;
	}

	public void setTestCaseResponseHolder(RestHttpResponseHolder httpResponseHolder) {
		this.testCaseResponseHolder.set(httpResponseHolder);
	}

	public void setTestCaseHttpResponse(String testCaseHttpResponse) {
		this.testCaseHttpResponse.set(testCaseHttpResponse);
	}

	public void setTestCaseAssertionNode(String testCaseAssertionNode) {
		this.testCaseAssertionNode.set(testCaseAssertionNode);
	}

	public void setTestCaseAssertionNodeValue(String testCaseAssertionNodeValue) {
		this.testCaseAssertionNodeValue.set(testCaseAssertionNodeValue);
	}

	public void setTestCasePreProcessNode(String testCasePreProcessNode) {
		this.testCasePreProcessNode.set(testCasePreProcessNode);
	}

	public void setTestCasePreProcessValue(String testCasePreProcessValue) {
		this.testCasePreProcessValue.set(testCasePreProcessValue);
	}

	public void setTestCaseHeaderParameter(String testCaseHeaderParameter) {
		this.testCaseHeaderParameter.set(testCaseHeaderParameter);
	}

	public void setTestCaseHeaderValue(String testCaseHeaderValue) {
		this.testCaseHeaderValue.set(testCaseHeaderValue);
	}

	public void setHeadersMap(String headerKey, String headerValue) {
		getHeadersMap().put(headerKey, headerValue);
	}

	public void setRestService(String restService) {
		this.restService.set(restService);
	}

	public void setEndPointURL(String endPointURL) {
		this.endPointURL.set(endPointURL);
	}
	
	public void setApplicationName(String applicationName) {
		this.applicationName.set(applicationName);
	}

	public void setTestCasePreProcessNodeName(String testCasePreProcessNodeName) {
		this.testCasePreProcessNodeName.set(testCasePreProcessNodeName);
	}

	public void setTestSuiteLevelPropertyMap(Map<String, String> testSuiteLevelPropertyMap) {
		TestExecutionDataHolder.testSuiteLevelPropertyMap = testSuiteLevelPropertyMap;
	}

	synchronized public static HashMap<String, String> getQueryParamertersMap() {
		return queryParamertersMap.get();
	}

	public synchronized void setFileUploadPath(String attachmentPath) {
		this.attachmentPath.set(attachmentPath);
	}

	public synchronized static void setTestCaseResponseMap(HashMap<String, String> testCaseResponseMap) {
		TestExecutionDataHolder.testCaseResponseMap.set(testCaseResponseMap);
	}

	public static void setTestResultsMap(String headerKey, String headerValue) {
		testResultsMap.get().put(headerKey, headerValue);
	}

	public static void setTestStepsResultLogs(String message) {
		if (null != testStepsResultLogs.get())
			testStepsResultLogs.set(testStepsResultLogs.get() + "<br>" + message);
		else
			testStepsResultLogs.set(message);
	}

	
}
