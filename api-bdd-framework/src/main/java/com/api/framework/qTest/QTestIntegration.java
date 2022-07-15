package com.api.framework.qTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.jsonUtils.JsonHandler;
import com.api.framework.common.PropertyHolder;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.reporting.ExtentLogger;

public class QTestIntegration {

	private static final Logger logger = LoggerFactory.getLogger(QTestIntegration.class);
	private static HashMap<String, String> headerMap = new HashMap<>();
	private static String qTestServerURL;
	private static boolean qTestDetailsPresent = true;

	static {
		if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("ModuleId"))
			TestContext.getQTestDataHolder().setTestCasesModuleId(PropertyHolder.testSuiteConfigurationsProperties.getProperty("ModuleId"));
		else {
			logger.error("Please specify the 'ModuleId' in 'qtest-configuration.properties' file!!!");
			qTestDetailsPresent = false;
		}

		if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("TestExecCycleId"))
			TestContext.getQTestDataHolder().setTestExecCycleId(PropertyHolder.testSuiteConfigurationsProperties.getProperty("TestExecCycleId"));
		else {
			logger.error("Please specify the 'TestExecCycleId' in 'qtest-configuration.properties' file!!!");
			qTestDetailsPresent = false;
		}

		if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("ProjectId"))
			TestContext.getQTestDataHolder().setProjectId(PropertyHolder.testSuiteConfigurationsProperties.getProperty("ProjectId"));
		else {
			logger.error("Please specify the 'ProjectId' in 'qtest-configuration.properties' file!!!");
			qTestDetailsPresent = false;
		}

		if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("QTestServerURL")) {
			qTestServerURL = PropertyHolder.testSuiteConfigurationsProperties.getProperty("QTestServerURL") + "/api/v3/projects/" + TestContext.getQTestDataHolder().getProjectId();
			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("token")) {
				setupHeaders();
			} else {
				logger.error("Please specify the QTest API 'token' in 'qtest-configuration.properties' file!!!");
				qTestDetailsPresent = false;
			}

		} else {
			logger.error("Please specify the 'QTestServerURL' in 'qtest-configuration.properties' file!!!");
			qTestDetailsPresent = false;
		}

	}

	public static void getAllTestCasesUsingModuleId(String moduleId) {
		RequestHandler req = new RequestHandler();
		List<String> moduleIdList = new ArrayList<>();
		if (qTestDetailsPresent) {
			String uri = qTestServerURL + "/modules?parentId=" + moduleId + "&expand=descendants";
			logger.info("QTest Server URL :" + uri);
			String resp = req.sendGetRestApiToServer(uri, headerMap);
			if(resp.contains("invalid_token")) {
				logger.error("!!! Bearer token used is invalid, please verify bearer token QTest configuration details \n"+resp.toString());
				TestContext.getQTestDataHolder().setQTestIntegrationStatus(false);
				return;
			}
			if(resp.contains("Project not found")) {
				logger.error("!!! Project not found, please verify project ID QTest configuration details \n"+resp.toString());
				TestContext.getQTestDataHolder().setQTestIntegrationStatus(false);
				return;
			}
			if(resp.contains("Parent module does not exist")) {
				logger.error("!!! Parent module does not exist, please verify module ID in QTest configuration details \n"+resp.toString());
				TestContext.getQTestDataHolder().setQTestIntegrationStatus(false);
				return;
			}
			
			moduleIdList = req.getAllNodeValue(resp, "$..id");
			moduleIdList.add(moduleId);
			for (String module : moduleIdList) {
				getAllTestCases(module, headerMap);
			}
			
			if (TestContext.automationContentMap.size() == 0)
				logger.error("!!! No test cases found under module : " + moduleId +". Please verify the module Id\n");
			
		} else
			logger.error("QTest 'ProjectId', 'Test Case Module Id' , 'TestExecCycleId' is not specifed in 'qtest-configuration.properties' file!!!");

	}

	private static void setupHeaders() {
		headerMap.put("Content-Type", "application/json");
		headerMap.put("Authorization","Bearer " + PropertyHolder.testSuiteConfigurationsProperties.getProperty("token"));
	}

	private static void getAllTestCases(String moduleId, HashMap<String, String> headerMap) {

		RequestHandler req = new RequestHandler();
		try {
			if (qTestDetailsPresent && TestContext.getQTestDataHolder().getQTestIntegrationStatus()) {
				String uri = qTestServerURL + "/test-cases?expandProps=false&size=100000&parentId=" + moduleId;
				String resp = req.sendGetRestApiToServer(uri, headerMap);
				List<String> testCaseIdList = new ArrayList<>();
				testCaseIdList = req.getAllNodeValue(resp, "$..pid");
				for (String tc : testCaseIdList) {
					String contentId = req.getNodeValueForQTest(resp, "$..[?(@.pid == '" + tc + "')].id");
					TestContext.automationContentMap.put(tc, contentId);
				}
			} else
				logger.error("Required QTest details are missing please check 'qtest-configuration.properties' file!!!");
		} catch (Exception e) {
			logger.error("!!!!Failed to get all test cases details from QTest server.");
			ExtentLogger.error("!!!!Failed to get all test cases details from QTest server.");
			ExtentLogger.error(e);
		}
	}

	public static void updateTestResults() {
		if (qTestDetailsPresent && TestContext.getQTestDataHolder().getAutomationContent() != null) {
			try {
				String uri = qTestServerURL + "/test-cases/" + TestContext.getQTestDataHolder().getAutomationContent();
				RequestHandler req = new RequestHandler();
				String resp = req.sendGetRestApiToServer(uri, headerMap);
				if (req.getNodeValueForQTest(resp, "$.id") != null && req.getNodeValueForQTest(resp, "$.name") != null) {
					TestContext.getQTestDataHolder().setAutomationContent(req.getNodeValueForQTest(resp, "$.id"));
					TestContext.getQTestDataHolder().setTestName(req.getNodeValueForQTest(resp, "$.name"));
					TestContext.getQTestDataHolder().setTestId(req.getNodeValueForQTest(resp, "$.pid"));
					String requestData = prepareQTestResult(resp);

					//logger.info("QTest test result request body : " + requestData);
					String response = postTestResults(requestData, headerMap);
	
					if (response.contains("Post request failed with error")) {
						ExtentLogger.info(response);
						logger.error(response);
					} else
						logger.info("QTest Server Response after updating the test results : " + response);
				} else
					logger.error("Failed to get test case data from server!!! Please check network/proxy settings");

			} catch (Exception e) {
				e.printStackTrace();
				ExtentLogger.error(e);
			}
		} else {
			logger.warn("!!! Automation content id associated with the test case is not found, skipping uploading test results to QTest server");
			ExtentLogger.info("!!! Automation content id associated with the test case is not found, skipping uploading test results to QTest server");
		}
	}

	private static String postTestResults(String postData, HashMap<String, String> headerMap) {
		String uri = qTestServerURL + "/auto-test-logs?type=automation";
		RequestHandler req = new RequestHandler();
		String resp = req.sendPostRestApiToServer(postData, uri, headerMap);
		return resp;
	}

	private static String prepareQTestResult(String testCaseDetails) {
		RequestHandler req = new RequestHandler();
		JSONObject jsonobject = new JSONObject("{\"test_cycle\" : \"\",\"test_logs\" : [ {\"status\" : \"\",\"test_step_logs\" : [], \"exe_start_date\" : \"\",\"exe_end_date\" : \"\",\"module_names\" : [ \"TestCases\", \"Miscellaneous\" ],\"name\" : \"\",\"automation_content\" : \"\",\"attachments\" :[]}]}");
		String requestData = req.updateJsonNodeValueInQTest(jsonobject.toString(), "$.test_cycle", TestContext.getQTestDataHolder().getTestExecCycleId());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].status", TestContext.getQTestDataHolder().getTestStatus());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].exe_start_date", TestContext.getQTestDataHolder().getTestExecutionStartTime());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].exe_end_date", TestContext.getQTestDataHolder().getTestExecutionEndtime());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].name", TestContext.getQTestDataHolder().getTestName());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].automation_content", TestContext.getQTestDataHolder().getAutomationContent());
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].module_names","[" + TestContext.getQTestDataHolder().geteExecutionModuleName() + "]");

		if (null != TestContext.getQTestDataHolder().getAttachmentPath() || null != TestContext.getQTestDataHolder().getScreenshotPath() || null != TestExecutionDataHolder.getTestResultsMap()) {
			JSONArray attachmentArr = new JSONArray();
			String attachementData = EncodingAPI.encodeFileToBase64Binary(TestContext.getQTestDataHolder().getAttachmentPath());
			
			if (null != attachementData) {
				JSONObject attachmentJson = new JSONObject();
				attachmentJson.put("name", TestContext.getQTestDataHolder().getTestName() + ".html");
				attachmentJson.put("content_type", "application/htm");
				attachmentJson.put("data", attachementData);
				attachmentJson.put("author", new JSONObject());
				attachmentArr.put(attachmentJson);
			} 
			
			String testStepResult = EncodingAPI.encodeInputStringToBase64Binary(generateReportForEachTestCase());
			if	(null != testStepResult){
				JSONObject attachmentJson = new JSONObject();
				attachmentJson.put("name", TestContext.getQTestDataHolder().getTestName()+"_TestScenarioReport.html");
				attachmentJson.put("content_type", "application/htm");
				attachmentJson.put("data", testStepResult);
				attachmentJson.put("author", new JSONObject());
				attachmentArr.put(attachmentJson);
			}

			String snapshotData = EncodingAPI.encodeFileToBase64Binary(TestContext.getQTestDataHolder().getScreenshotPath());
			if (null != snapshotData) {
				JSONArray screenshotArr = new JSONArray();
				JSONObject screenshotJson = new JSONObject();
				screenshotJson.put("name", TestContext.getQTestDataHolder().getTestName() + ".png");
				screenshotJson.put("content_type", "image/png");
				screenshotJson.put("data", snapshotData);
				screenshotArr.put(screenshotJson);
				attachmentArr.put(screenshotJson);
			}
			requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].attachments", attachmentArr.toString());
		}
		JSONArray jsonArray = new JSONArray();
		int testStepCount = JsonHandler.getJsonNodeCountFromJsonPath("$.test_steps[?(@.order)]", testCaseDetails);
		for (int i=1; i <= testStepCount; i++) {
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("description", req.getNodeValueForQTest(testCaseDetails, "$.test_steps[" + (i - 1) + "].description"));

			if (null != TestContext.getQTestDataHolder().getActualTestResult() && i == testStepCount)
				jsonObj.put("actual_result", TestContext.getQTestDataHolder().getActualTestResult());
			else
				jsonObj.put("actual_result", req.getNodeValueForQTest(testCaseDetails, "$.test_steps[" + (i - 1) + "].expected"));

			jsonObj.put("expected_result", req.getNodeValueForQTest(testCaseDetails, "$.test_steps[" + (i - 1) + "].expected"));
			jsonObj.put("status", TestContext.getQTestDataHolder().getTestStatus());
			jsonObj.put("order", i);
			jsonObj.put("attachments", new JSONArray());
			jsonArray.put(jsonObj); 
		}
		requestData = req.updateJsonNodeValueInQTest(requestData, "$.test_logs[0].test_step_logs", jsonArray.toString());
		return requestData;
	}
	
	/**
	 * This method is used to create HTML Report for each Test Case
	 * @return String - Returns Test Step Result as a String 
	 */
	public static String generateReportForEachTestCase() {
		StringBuilder htmlStringBuilder = new StringBuilder();
		String tcId = TestExecutionDataHolder.getTestResultsMap().get("TC_ID");
		String scenarioName = TestExecutionDataHolder.getTestResultsMap().get("SCENARIO_NAME");
		String testStepDetails = TestExecutionDataHolder.getTestStepsResultLogs();

		htmlStringBuilder.append("<html><head><title>Test Scenario Execution Report</title></head>");
		htmlStringBuilder.append("<body><h3 style=\"font-family: Verdana;\"> Test Scenario Execution Report </h3>");
		htmlStringBuilder.append(
				"<h5 style=\"font-family: Verdana; text-align:left\"> Please see the information below for your test execution. </h5>");
		htmlStringBuilder.append("<table style=\"table-layout: fixed; width: 100%;\" >");

		htmlStringBuilder.append("<thead style=\"background: #0B6FA4; border-bottom: 5px solid #FFFFFF;\">");
		htmlStringBuilder.append(
				"<tr><th style=\"border: 1px solid #FFFFFF; padding: 15px 50px; font-size: 12px; font-weight: bold; color: #FFFFFF; border-left: 2px solid #FFFFFF; width : 75px\"> TC ID </th>");
		htmlStringBuilder.append(
				"<th style=\"border: 1px solid #FFFFFF; padding: 15px 100px; font-size: 12px; font-weight: bold; color: #FFFFFF; border-left: 2px solid #FFFFFF; width : 150px\"> SCENARIO NAME </th>");
		htmlStringBuilder.append(
				"<th style=\"border: 1px solid #FFFFFF; padding: 15px 15px; font-size: 12px; font-weight: bold; color: #FFFFFF; border-left: 2px solid #FFFFFF;\"> TEST STEP DETAILS </th></tr></thead>");

		htmlStringBuilder.append("<tr><td style=\"border: 1px solid #FFFFFF; padding: 3px 5px word-wrap: break-word;\">"
				+ tcId + "</td>");
		htmlStringBuilder.append("<td style=\"border: 1px solid #FFFFFF; padding: 3px 5px word-wrap: break-word;\">"
				+ scenarioName + "</td>");

		htmlStringBuilder.append("<td style=\"word-wrap: break-word;\">" + testStepDetails + "</td>");

		htmlStringBuilder.append("</table>" + "</body>" + "</html>");

		return htmlStringBuilder.toString();
	}

}
