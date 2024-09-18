package com.api.framework.test.stepDefs;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import com.api.framework.xmlUtils.XmlHandler;
import org.apache.http.HttpEntity;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.NTCredentials;
import org.apache.http.client.config.AuthSchemes;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.mime.MultipartEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HttpContext;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.api.framework.common.ParameterEvaluator;
import com.api.framework.common.PropertyHolder;
import com.api.framework.common.QRCodeReader;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.httpUtils.RestHttpHandlerObjectFactory;
import com.api.framework.httpUtils.RestHttpResponseHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.jsonUtils.JsonHandler;
import com.api.framework.message.processor.IMessageProcessor;
import com.api.framework.message.processor.MessageProcessorFactory;
import com.api.framework.reporting.ExtentLogger;
import com.api.framework.reporting.ExtentReportTestFactory;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.google.zxing.NotFoundException;
import com.rally.utils.RallyContext;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RestApiStepDefinitions {

	private static final Logger logger = LoggerFactory.getLogger(RestApiStepDefinitions.class);
	private static HttpContext localContext = null;
	private HashMap<String, String> queryParams = new HashMap<String, String>();
	private URIBuilder uriBuilder;
	private HttpEntity entity = null;
	private MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
	private UrlEncodedFormEntity urlEncodedFormEntity = null;
	private List<BasicNameValuePair> parameterNameValuePairs = new ArrayList<BasicNameValuePair>();

	@Given("the user is verifying {string} service")
	public void the_user_wants_to_verify(String restService) {

		TestContext.getTestExecutionDataHolder().setRestService(restService);
	}

	@Given("Test Case id is {string}")
	public void test_Case_id_is(String testCaseID) {
		testCaseID = ParameterEvaluator.evaluateParameter(testCaseID);
		TestContext.getTestExecutionDataHolder().setTestCaseID(testCaseID);
		ExtentLogger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());
		logger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());

		String environment_name = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(
				PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.base.url"));

		ExtentLogger.info("Environment is set as : " + environment_name);
		ExtentLogger
				.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		logger.info("Environment is set as : " + environment_name);
		logger.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		// Clearing the headers map to wipe out previous values
		TestContext.getTestExecutionDataHolder().getHeadersMap().clear();

	}

	/**
	 * Step Definition for using qTest Integration Capability of framework
	 * 
	 * @param testId     - Test Case Id as in the qTest
	 * @param moduleName - Name of the module where results can be stored
	 */
	@Given("user execute testcase Id {string} and module {string}")
	public void user_execute_testcase_Id_and_module(String testId, String moduleName) {
		testId = ParameterEvaluator.evaluateParameter(testId);
		moduleName = ParameterEvaluator.evaluateParameter(moduleName);
		TestContext.getQTestDataHolder().setTestIdAndModuleName(testId, moduleName);

		TestContext.getTestExecutionDataHolder().setTestCaseID(testId);
		ExtentLogger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());
		logger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());

		String environment_name = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(
				PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.base.url"));

		// Clearing the headers map to wipe out previous values
		TestContext.getTestExecutionDataHolder().getHeadersMap().clear();

		ExtentLogger.info("Environment is set as : " + environment_name);
		ExtentLogger
				.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		logger.info("Environment is set as : " + environment_name);
		logger.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());

	}

	@Given("user execute testcase Id {string} and module {string} and sets attachment path as {string}")
	public void user_execute_testcase_Id_and_module_and_sets_attachment_path(String testId, String moduleName,
			String attachmentPath) {
		testId = ParameterEvaluator.evaluateParameter(testId);
		moduleName = ParameterEvaluator.evaluateParameter(moduleName);
		TestContext.getQTestDataHolder().setTestIdAndModuleName(testId, moduleName);
		// Attachment which will be attached to test case in QTest
		TestContext.getQTestDataHolder().setAttachmentPath(attachmentPath);

		TestContext.getTestExecutionDataHolder().setTestCaseID(testId);
		ExtentLogger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());
		logger.info("Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());

		String environment_name = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(
				PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.base.url"));

		// Clearing the headers map to wipe out previous values
		TestContext.getTestExecutionDataHolder().getHeadersMap().clear();

		ExtentLogger.info("Environment is set as : " + environment_name);
		ExtentLogger
				.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		logger.info("Environment is set as : " + environment_name);
		logger.info("Application URL is : " + TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());

	}

	@When("the user gets {string} request template having name as {string}")
	public void the_user_gets_request_template_having_name_as(String messageFormat, String requestTemplateName) {

		requestTemplateName = ParameterEvaluator.evaluateEndpointUri(requestTemplateName);
		TestContext.setRestApiStepDefinitionsInstance(this);

		TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
		IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
				.getMessageProcessorInstance(messageFormat);
		MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);

		if (!requestTemplateName.trim().equalsIgnoreCase("null"))
			TestContext.getTestExecutionDataHolder()
					.setTestCaseTemplateRequest(UtilityFunctions.getTemplateRequestFromReqPath(requestTemplateName,
							TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat(),
							TestContext.getTestExecutionDataHolder().getTestCaseMessageName()));
		else
			logger.info("Warning! You are passing Request Template as Empty.");
	}

	@When("the user sets the value of request node {string} as {string}")
	public void the_user_sets_the_value_of_request_node_as(String requestNodeXpath, String requestNodeValue) {

		requestNodeValue = requestNodeValue.equals("NULL") ? null : requestNodeValue;

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);
		requestNodeValue = ParameterEvaluator.evaluateParameter(requestNodeValue);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCasePreProcessValue(requestNodeValue);
		TestContext.getTestExecutionDataHolder().setTestCaseTemplateRequest(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPreProcessModifyNodeValueInRequest(
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessValue()));
	}

	@When("the user sets the request header parameter {string} as {string}")
	public void the_user_sets_the_request_header_parameter_as(String headerKey, String headerValue) {

		headerKey = ParameterEvaluator.evaluateParameter(headerKey);
		headerValue = ParameterEvaluator.evaluateParameter(headerValue);

		TestContext.getTestExecutionDataHolder().setTestCaseHeaderParameter(headerKey);
		TestContext.getTestExecutionDataHolder().setTestCaseHeaderValue(headerValue);
		TestContext.getTestExecutionDataHolder().setHeadersMap(
				TestContext.getTestExecutionDataHolder().getTestCaseHeaderParameter(),
				TestContext.getTestExecutionDataHolder().getTestCaseHeaderValue());
		ExtentLogger.info("Key " + TestContext.getTestExecutionDataHolder().getTestCaseHeaderParameter() + " Value "
				+ TestContext.getTestExecutionDataHolder().getTestCaseHeaderValue() + " added to header");

		logger.info("Key " + TestContext.getTestExecutionDataHolder().getTestCaseHeaderParameter() + " Value "
				+ TestContext.getTestExecutionDataHolder().getTestCaseHeaderValue() + " added to header");
	}

	@When("the user sets the request windows ntlm authentication")
	public void windows_ntlm_auth() {
		localContext = new HttpClientContext();
		String username = PropertyHolder.testSuiteConfigurationsProperties.getProperty("NTLM_UserName");
		String password = PropertyHolder.testSuiteConfigurationsProperties.getProperty("NTLM_Password");
		String host = PropertyHolder.testSuiteConfigurationsProperties.getProperty("NTLM_Host");
		String domain = PropertyHolder.testSuiteConfigurationsProperties.getProperty("NTLM_Domain");
		TestContext.getCredsProvider().setCredentials(AuthScope.ANY,
				new NTCredentials(username, password, host, domain));
		RequestConfig.custom().setTargetPreferredAuthSchemes(Arrays.asList(AuthSchemes.NTLM)).build();
		((HttpClientContext) localContext).setCredentialsProvider(TestContext.getCredsProvider());
		TestContext.setCredsProvider(TestContext.getCredsProvider());
	}

	@When("the user sends the {string} request to base URI")
	public void the_user_sends_the_request_to_base_URI(String restHttpMethod) {

		ExtentLogger.info("REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("REST Method being executed :" + restHttpMethod);

		if (!TestExecutionDataHolder.getQueryParamertersMap().isEmpty()) {
			logger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());
			ExtentLogger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());

			try {
				if (null != TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl()) {
					uriBuilder = new URIBuilder(TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
				} else
					logger.error(
							"****** ERROR !!! 'application.base.url' is 'null' or not defined in environment specific property file");

			} catch (URISyntaxException e) {
				logger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify base uri in property file.");
				ExtentLogger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify base uri in property file.");
				e.printStackTrace();
			}

			for (Map.Entry<String, String> entry : TestExecutionDataHolder.getQueryParamertersMap().entrySet())
				uriBuilder.setParameter(entry.getKey(), entry.getValue());

			TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(uriBuilder.toString());
		}

		if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
			ExtentLogger.info("Request Body : \n");
			ExtentLogger.info(MarkupHelper
					.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));

			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

		} else
			logger.info("Warning! You are passing Request Template as Empty.");

		ExtentLogger.info("REST API request will be sent to <b> Base URL </b> :"
				+ TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		logger.info("REST API request will be sent to Base URL : "
				+ TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());

		TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
		TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl(),
						TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext, entity,
						urlEncodedFormEntity));

		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());

	}

	@When("the user sends the {string} request to endpoint URI {string}")
	public void the_user_sends_the_request_to_endpoint_URI(String restHttpMethod, String endPoint) {

		ExtentLogger.info("REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("REST Method being executed :" + restHttpMethod);

		endPoint = ParameterEvaluator.evaluateEndpointUri(endPoint);

		if (!TestExecutionDataHolder.getQueryParamertersMap().isEmpty()) {
			logger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());
			ExtentLogger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());

			try {
				if (null != TestContext.getTestExecutionDataHolder().getRestService()) {
					uriBuilder = new URIBuilder(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
									+ "/" + TestContext.getTestExecutionDataHolder().getRestService() + endPoint);
				} else
					uriBuilder = new URIBuilder(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
									+ endPoint);
			} catch (URISyntaxException e) {
				logger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify endpoint uri.");
				ExtentLogger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify endpoint uri.");
				e.printStackTrace();
			}

			for (Map.Entry<String, String> entry : TestExecutionDataHolder.getQueryParamertersMap().entrySet())
				uriBuilder.setParameter(entry.getKey(), entry.getValue());

			TestContext.getTestExecutionDataHolder().setEndPointURL(uriBuilder.toString());

		} else {
			if (null != TestContext.getTestExecutionDataHolder().getRestService()) {
				TestContext.getTestExecutionDataHolder().setEndPointURL(
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri") + "/"
								+ TestContext.getTestExecutionDataHolder().getRestService() + endPoint);
			} else
				TestContext.getTestExecutionDataHolder().setEndPointURL(
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
								+ endPoint);
		}

		ExtentLogger.info("REST API request will be sent to <b> End point URL </b> :"
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());
		logger.info("REST API request will be sent to End point URL : "
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());

		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")
				|| restHttpMethod.contains("DELETE")) {
			if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
				ExtentLogger.info("Request Body : \n");

				ExtentLogger.info(MarkupHelper
						.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
				if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
								.equalsIgnoreCase("yes"))
					logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

			} else
				logger.info("Warning! You are passing Request Template as Empty.");
		}

		TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
		TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getEndPointURL(),
						TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext, entity,
						urlEncodedFormEntity));

		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance()
					.getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
					.getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());
	}

	@When("the user sends the {string} request to endpoint URI {string} which download image {string}")
	public void the_user_sends_the_request_to_endpoint_URI_Which_Download_Image(String restHttpMethod, String endPoint,
			String fileName) {

		ExtentLogger.info("REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("REST Method being executed :" + restHttpMethod);

		endPoint = ParameterEvaluator.evaluateEndpointUri(endPoint);

		if (null != TestContext.getTestExecutionDataHolder().getRestService()) {
			TestContext.getTestExecutionDataHolder().setEndPointURL(
					PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri") + "/"
							+ TestContext.getTestExecutionDataHolder().getRestService() + endPoint);
		} else {
			TestContext.getTestExecutionDataHolder().setEndPointURL(
					PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
							+ endPoint);
		}

		ExtentLogger.info("REST API request will be sent to <b> End point URL </b> :"
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());
		logger.info("REST API request will be sent to End point URL : "
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());

		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")) {
			ExtentLogger.info("Request sent to Server : \n");

			if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
				ExtentLogger.info(MarkupHelper
						.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
				if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
								.equalsIgnoreCase("yes"))
					logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

			} else
				logger.info("Warning! You are passing Request Template as Empty.");
		}

		TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
		TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseAsImageUsingHttpRestMethod(
						restHttpMethod, TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getEndPointURL(),
						TestContext.getTestExecutionDataHolder().getHeadersMap(), fileName));

		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance()
					.getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
					.getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());

	}

	@When("the user stores response node {string} value in property {string}")
	public void the_user_stores_response_node_value_in_property(String postProcessNodeXpath,
			String variableNameToStore) {

		postProcessNodeXpath = ParameterEvaluator.evaluateParameter(postProcessNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCaseLevelPropertyMap(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPostProcessOnTestResponse(
						TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap(), postProcessNodeXpath,
						variableNameToStore));
	}

	@Then("the user verifies response value of node {string} as {string}")
	public void the_user_verifies_response_value_of_node_as(String assertionNodeXpath, String assertionValue) {
		// Check if the value is present propertyValueMap
		assertionNodeXpath = ParameterEvaluator.evaluateParameter(assertionNodeXpath);
		assertionValue = ParameterEvaluator.evaluateParameter(assertionValue);

		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNode(assertionNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNodeValue(assertionValue);
		MessageProcessorFactory.getIMessageProcessorTypeInstance().applyAssertionsOnTestResponse(
				TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
				TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNode(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNodeValue());
	}

	@Then("the user verifies status code as {string}")
	public void the_user_verifies_status_code_as(String expectedStatusCode) {
		// Write code here that turns the phrase above into concrete actions
		int actualStatusCode = RestHttpResponseHolder.getStatusCode();
		if (actualStatusCode == Integer.parseInt(expectedStatusCode)) {
			ExtentLogger.info("Status code is matching with expected status code - " + actualStatusCode + ".");
			logger.info("Status code is matching with expected status code - " + actualStatusCode + ".");
		} else {
			ExtentLogger.error("!!! Status code is NOT matching with expected status code - actualStatusCode : "
					+ actualStatusCode + " expectedStatusCode : " + expectedStatusCode);
			logger.error("!!! Status code is NOT matching with expected status code - actualStatusCode : "
					+ actualStatusCode + " expectedStatusCode : " + expectedStatusCode);
			Assert.fail("Status Code Mismatch !!!");

		}
	}

	@When("the user deletes request node having path as {string}")
	public void the_user_deletes_request_node_having_path_as(String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCaseTemplateRequest(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPreProcessDeleteNodeInRequest(
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode()));
	}

	@When("the user creates preceding-sibling with name {string} to request node having path {string}")
	public void the_user_creates_proceding_sibling_with_name_to_request_node_as(String nodeName,
			String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);
		nodeName = ParameterEvaluator.evaluateParameter(nodeName);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNodeName(nodeName);
		TestContext.getTestExecutionDataHolder().setTestCaseTemplateRequest(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPreProcessAddPrecedingNodeInRequest(
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNodeName()));
	}

	@When("the user creates following-sibling with name {string} to request node having path {string}")
	public void the_user_creates_following_sibling_with_name_to_request_node_as(String nodeName,
			String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);
		nodeName = ParameterEvaluator.evaluateParameter(nodeName);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNodeName(nodeName);
		TestContext.getTestExecutionDataHolder().setTestCaseTemplateRequest(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPreProcessAddFollowingNodeInRequest(
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNodeName()));
	}

	@When("the user creates child with name {string} to request node having path {string}")
	public void the_user_creates_child_with_name_to_request_node_as(String nodeName, String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);
		nodeName = ParameterEvaluator.evaluateParameter(nodeName);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNodeName(nodeName);
		TestContext.getTestExecutionDataHolder().setTestCaseTemplateRequest(
				MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPreProcessAddChildNodeInRequest(
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode(),
						TestContext.getTestExecutionDataHolder().getTestCasePreProcessNodeName()));
	}

	@When("the user generates {string} and save in property {string} at test case level")
	public void the_user_generates_and_save_in_test_case_property(String keywordString, String propertyName) {
		ParameterEvaluator.setTestCaseLevelProperty(keywordString, propertyName);
	}

	@When("the user generates {string} and save in property {string} at test suite level")
	public void the_user_generates_and_save_in_test_suite_property(String keywordString, String propertyName) {
		ParameterEvaluator.setTestSuiteLevelProperty(keywordString, propertyName);
	}

	@Then("the user verifies response value of node {string} matches regex {string}")
	public void the_user_verifies_response_value_of_node_matches_regex(String assertionNodeXpath, String regex) {
		String formattedRegex = "<<<REGEX_" + regex + ">>>";
		assertionNodeXpath = ParameterEvaluator.evaluateParameter(assertionNodeXpath);

		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNode(assertionNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNodeValue(formattedRegex);

		MessageProcessorFactory.getIMessageProcessorTypeInstance().applyAssertionsOnTestResponse(
				TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
				TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNode(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNodeValue());
	}

	@When("the user add mutiple child nodes {string} to request node having path {string}")
	public void the_user_add_multiple_child_nodes_to_request_node_as(String nodesString, String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);
		nodesString = ParameterEvaluator.evaluateParameter(nodesString);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNodeName(nodesString);
		TestContext.getTestExecutionDataHolder()
				.setTestCaseTemplateRequest(MessageProcessorFactory.getIMessageProcessorTypeInstance()
						.applyPreProcessAddMultipleChildNodesInRequest(
								TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
								TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode(),
								TestContext.getTestExecutionDataHolder().getTestCasePreProcessNodeName()));
	}

	@When("the user verifies the presence of request node having path {string}")
	public void the_user_checks_presence_of_request_node_as(String requestNodeXpath) {

		requestNodeXpath = ParameterEvaluator.evaluateParameter(requestNodeXpath);

		TestContext.getTestExecutionDataHolder().setTestCasePreProcessNode(requestNodeXpath);

		MessageProcessorFactory.getIMessageProcessorTypeInstance().verifyPresenceOfNodeInTestRequest(
				TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
				TestContext.getTestExecutionDataHolder().getTestCasePreProcessNode());
	}

	@Then("the user verifies the presence of response node having path {string}")
	public void the_user_checks_presence_of_response_node_as(String responseNodeXpath) {
		responseNodeXpath = ParameterEvaluator.evaluateParameter(responseNodeXpath);

		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNode(responseNodeXpath);

		MessageProcessorFactory.getIMessageProcessorTypeInstance().verifyPresenceOfNodeInTestResponse(
				TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNode());
	}

	@Then("Decode QR code from path {string} and verifies value of node {string} as {string}")
	public void decode_QR_code_from_path_and_verifies_value_of_node_as(String path, String node, String value) {
		JSONObject jsonData = null;
		try {
			jsonData = QRCodeReader.readQRCode(path);
		} catch (NotFoundException | IOException e) {
			logger.error(
					"****** ERROR !!! There is some problem with the QRCode image or its path. Please verify QRCode image or it's path");
			ExtentLogger.error(
					"****** ERROR !!! There is some problem with the QRCode image or its path. Please verify QRCode image or it's path");
			e.printStackTrace();
		}
		logger.info("The JSON Data is :" + jsonData);
		Assert.assertEquals(jsonData.get(node), value);
		File file = new File(path);
		file.delete();
	}

	@When("the user sets the request query parameters from datatable")
	public void the_user_sets_the_request_query_parameters(io.cucumber.datatable.DataTable dataTable) {
		List<Map<String, String>> data = dataTable.asMaps(String.class, String.class);

		for (Map<String, String> map : data)
			queryParams.put(map.get("key"), map.get("value"));

		TestExecutionDataHolder.getQueryParamertersMap().putAll(queryParams);
	}

	@When("the user sets the request query parameter {string} as {string}")
	public void the_user_sets_the_request_query_parameters_as(String strKey, String strValue) {
		TestExecutionDataHolder.getQueryParamertersMap().put(strKey, ParameterEvaluator.evaluateParameter(strValue));

	}

	@When("the user sets the request body parameter {string} as file upload path {string}")
	public void the_user_sets_the_request_body_parameter_as_file_upload_path(String strMulitpartData,
			String fileUploadPath) {
		String resultFolderPath = System.getProperty("user.dir") + fileUploadPath;
		String separator = System.getProperty("file.separator");
		String path = resultFolderPath.replace("/", separator);

		TestContext.getTestExecutionDataHolder().setFileUploadPath(path);
		ExtentLogger.info("File to upload is : " + path);
		logger.info("File to upload is : " + path);

		File file = new File(TestContext.getTestExecutionDataHolder().getFileUploadPath());
		FileBody fileBody = new FileBody(file);

		multipartEntityBuilder.addPart(strMulitpartData, fileBody);
		entity = multipartEntityBuilder.build();
	}

	@When("the user sets the request body parameter {string} as type text{string}")
	public void the_user_sets_the_request_body_parameter_as_type_text(String key, String value) {
		multipartEntityBuilder.addTextBody(key, value);
		entity = multipartEntityBuilder.build();
	}

	@When("the user sets the request body parameter as xxx-www-form-url-encoded {string} as {string}")
	public void the_user_sets_the_request_body_parameter_as_xxx_form_urlencoded(String parameterKey,
			String parameterValue) {

		parameterNameValuePairs.add(new BasicNameValuePair(parameterKey, parameterValue));

		try {
			urlEncodedFormEntity = new UrlEncodedFormEntity(parameterNameValuePairs);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		urlEncodedFormEntity.setContentType("application/x-www-form-urlencoded");

		ExtentLogger.info("Key " + parameterKey + " Value " + parameterValue
				+ " added to request body as xxx-www-form-url-encode parameter");
		logger.info("Key " + parameterKey + " Value " + parameterValue
				+ " added to request body as xxx-www-form-url-encode parameter");
	}
	
	@Given("user execute testcase Id {string} and testSet {string} in rally")
	public void user_execute_testcases_Id_and_testSet_in_Rally(String testId, String testSetId) {
		 RallyContext.getRallyDataHolder().setTestIdandTestSet(testId, testSetId);
		 RallyContext.getRallyDataHolder().setAttachmentPath("attachmentPath");
	}

	@When("the user sends the {string} request to endpoint URI {string} with retry count {string} and wait {string} seconds until status code as {string}")
	public void the_user_sends_the_request_to_endpoint_URI_with_retry_count_and_wait_seconds_until_status_code_as(String restHttpMethod, String endPoint, String retryCount, String waitTime, String expectedStatusCode){
		ExtentLogger.info("REST Method being executed : <b>" + restHttpMethod + "</b>");
		ExtentLogger.info("Retry Count : <b>" + retryCount + "</b>");
		ExtentLogger.info("Wait Time (in seconds) : <b>" + waitTime + "</b>");
		logger.info("REST Method being executed : {}", restHttpMethod);
		logger.info("Retry Count : {}", retryCount);
		logger.info("Wait Time (in seconds) : {}", waitTime);
		
		int sleepTime = UtilityFunctions.stringToInt(waitTime);
		int retryNumber = UtilityFunctions.stringToInt(retryCount);
		
		endPoint = ParameterEvaluator.evaluateEndpointUri(endPoint);
		uriBuilderBasedOnQueryParameterForEndPointURL(endPoint);
		retryBasedOnStatusCode(retryNumber, restHttpMethod, expectedStatusCode, sleepTime,"endPoint");

		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance().getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor().getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());
	}
		
	@When("the user sends the {string} request to base URI with retry count {string} and wait {string} seconds until status code as {string}")
	public void the_user_sends_the_request_to_base_URI_with_retry_count_and_wait_seconds_until_status_code_as(String restHttpMethod,String retryCount, String waitTime, String expectedStatusCode){
		ExtentLogger.info("REST Method being executed : <b>" + restHttpMethod + "</b>");
		ExtentLogger.info("Retry Count : <b>" + retryCount + "</b>");
		ExtentLogger.info("Wait Time (in seconds) : <b>" + waitTime + "</b>");
		logger.info("REST Method being executed : {}", restHttpMethod);
		logger.info("Retry Count : {}", retryCount);
		logger.info("Wait Time (in seconds) : {}", waitTime);
		
		int sleepTime = UtilityFunctions.stringToInt(waitTime);
		int retryNumber = UtilityFunctions.stringToInt(retryCount);
		
		uriBuilderBasedOnQueryParameterForBaseURL(restHttpMethod);

		if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
			ExtentLogger.info("Request Body : \n");
			ExtentLogger.info(MarkupHelper
					.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));

			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

		} else
			logger.info("Warning! You are passing Request Template as Empty.");
		
		retryBasedOnStatusCode(retryNumber, restHttpMethod, expectedStatusCode, sleepTime, "base");
		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());

	}
		
	@When("the user sends the {string} request to endpoint URI {string} with retry count {string} and wait {string} seconds until response value of node {string} as {string}")
	public void the_user_sends_the_request_to_endpoint_URI_with_retry_count_and_wait_seconds_until_response_value_of_node_as(String restHttpMethod, String endPoint, String retryCount, String waitTime, String nodePath, String expectedNodeValue){

		ExtentLogger.info("REST Method being executed : <b>" + restHttpMethod + "</b>");
		ExtentLogger.info("Retry Count : <b>" + retryCount + "</b>");
		ExtentLogger.info("Wait Time (in seconds) : <b>" + waitTime + "</b>");
		logger.info("REST Method being executed : {}", restHttpMethod);
		logger.info("Retry Count : {}", retryCount);
		logger.info("Wait Time (in seconds) : {}", waitTime);
		
		int sleepTime = UtilityFunctions.stringToInt(waitTime);
		int retryNumber = UtilityFunctions.stringToInt(retryCount);

		endPoint = ParameterEvaluator.evaluateEndpointUri(endPoint);
		uriBuilderBasedOnQueryParameterForEndPointURL(endPoint);		
		retryBasedOnNode(retryNumber, restHttpMethod, expectedNodeValue, sleepTime, nodePath, "endPoint");
		
		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance()
					.getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
					.getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());

		
	}
	
	@When("the user sends the {string} request to base URI with retry count {string} and wait {string} seconds until response value of node {string} as {string}")
	public void the_user_sends_the_request_to_base_URI_with_retry_count_and_wait_seconds_until_response_value_of_node_as(String restHttpMethod,String retryCount, String waitTime, String nodePath, String expectedNodeValue){
		ExtentLogger.info("REST Method being executed : <b>" + restHttpMethod + "</b>");
		ExtentLogger.info("Retry Count : <b>" + retryCount + "</b>");
		ExtentLogger.info("Wait Time (in seconds) : <b>" + waitTime + "</b>");
		logger.info("REST Method being executed : {}", restHttpMethod);
		logger.info("Retry Count : {}", retryCount);
		logger.info("Wait Time (in seconds) : {}", waitTime);
		
		int sleepTime = UtilityFunctions.stringToInt(waitTime);
		int retryNumber = UtilityFunctions.stringToInt(retryCount);
		
		uriBuilderBasedOnQueryParameterForBaseURL(restHttpMethod);

		if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
			ExtentLogger.info("Request Body : \n");
			ExtentLogger.info(MarkupHelper
					.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));

			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

		} else
			logger.info("Warning! You are passing Request Template as Empty.");
		
		retryBasedOnNode(retryNumber, restHttpMethod, expectedNodeValue, sleepTime, nodePath, "base");
		
		/*******
		 * Code block for handling Complex Json, where response is stored in a
		 * TestCaseResponseMap
		 ******/
		String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
		if (messageFormat.equalsIgnoreCase("JSON")
				&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
			try {
				JsonHandler.storeJsonInMap(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
						TestExecutionDataHolder.getTestCaseResponseMap());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ExtentLogger.info("Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());

	}

	@When("the user stores response node {string} value in property {string} at test suite level")
    public void the_user_stores_response_node_value_in_property_at_test_suite_level(String postProcessNodeXpath,
            String variableNameToStore) {

        postProcessNodeXpath = ParameterEvaluator.evaluateParameter(postProcessNodeXpath);
        TestContext.getTestExecutionDataHolder().setTestCaseLevelPropertyMap(
                MessageProcessorFactory.getIMessageProcessorTypeInstance().applyPostProcessOnTestResponse(
                        TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
                        TestContext.getTestExecutionDataHolder().getTestSuiteLevelPropertyMap(), postProcessNodeXpath,
                        variableNameToStore));
    }
	
	@SuppressWarnings("unused")
	private void uriBuilderBasedOnQueryParameterForEndPointURL(String endPoint) {
		
		if (!TestExecutionDataHolder.getQueryParamertersMap().isEmpty()) {
			logger.info("Query Parameters are : {}", TestExecutionDataHolder.getQueryParamertersMap());
			ExtentLogger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());

			try {
				if (null != TestContext.getTestExecutionDataHolder().getRestService()) {
					uriBuilder = new URIBuilder(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
									+ "/" + TestContext.getTestExecutionDataHolder().getRestService() + endPoint);
				} else
					uriBuilder = new URIBuilder(
							PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
									+ endPoint);
			} catch (URISyntaxException e) {
				logger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify endpoint uri.");
				ExtentLogger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify endpoint uri.");
				e.printStackTrace();
			}

			for (Map.Entry<String, String> entry : TestExecutionDataHolder.getQueryParamertersMap().entrySet())
				uriBuilder.setParameter(entry.getKey(), entry.getValue());

			TestContext.getTestExecutionDataHolder().setEndPointURL(uriBuilder.toString());

		} else {
			if (null != TestContext.getTestExecutionDataHolder().getRestService()) {
				TestContext.getTestExecutionDataHolder().setEndPointURL(
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri") + "/"
								+ TestContext.getTestExecutionDataHolder().getRestService() + endPoint);
			} else
				TestContext.getTestExecutionDataHolder().setEndPointURL(
						PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
								+ endPoint);
		}

		ExtentLogger.info("REST API request will be sent to <b> End point URL </b> :"
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());
		logger.info("REST API request will be sent to End point URL : "
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());
	}
		
	@SuppressWarnings("unused")
	private void retryBasedOnStatusCode(int retryNumber, String restHttpMethod, String expectedStatusCode, int sleepTime, String urlType) {
		
		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")
				|| restHttpMethod.contains("DELETE")) {
			if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
				ExtentLogger.info("Request Body : \n");

				ExtentLogger.info(MarkupHelper
						.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
				if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						.equalsIgnoreCase("yes"))
					logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());
			} else
				logger.info("Warning! You are passing Request Template as Empty.");
		}
		
		boolean success = false;
		int actualRetry = 0;
		try {

			for (int i = 0; i < retryNumber; i++) {
				actualRetry = i;
				
				TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
				TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

				if (urlType.equalsIgnoreCase("endPoint")) {
					TestContext.getTestExecutionDataHolder()
							.setTestCaseHttpResponse(RestHttpHandlerObjectFactory.getHttpHandlerInstance()
									.getHttpResponseUsingHttpRestMethod(restHttpMethod,
											TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
											TestContext.getTestExecutionDataHolder().getEndPointURL(),
											TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext,
											entity, urlEncodedFormEntity));
				} else {
					TestContext.getTestExecutionDataHolder()
							.setTestCaseHttpResponse(RestHttpHandlerObjectFactory.getHttpHandlerInstance()
									.getHttpResponseUsingHttpRestMethod(restHttpMethod,
											TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
											TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl(),
											TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext,
											entity, urlEncodedFormEntity));
				}
				
				int actualStatusCode = RestHttpResponseHolder.getStatusCode();
				if (Integer.parseInt(expectedStatusCode) == actualStatusCode) {
					ExtentLogger.info("Expected HTTP status code <b>" + expectedStatusCode
							+ "</b> matched with the actual HTTP status code <b>"
							+ RestHttpResponseHolder.getStatusCode() + "</b> after <b>" + (i + 1) + "</b> retry.");
					logger.info("Expected HTTP status code " + expectedStatusCode
							+ " matched with the actual HTTP status code " + RestHttpResponseHolder.getStatusCode()
							+ " after " + (i + 1) + " retry.");
					success = true;
					break;
				} else {
					ExtentLogger.warning("Expected HTTP status code <b>" + expectedStatusCode
							+ "</b> didn't matched with the actual HTTP status code <b>"
							+ RestHttpResponseHolder.getStatusCode() + "</b> after <b>" + (i + 1) + "</b> retry.");
					logger.warn("Expected HTTP status code " + expectedStatusCode
							+ " didn't matched with the actual HTTP status code "
							+ RestHttpResponseHolder.getStatusCode() + " after " + (i + 1) + " retry.");
					try {
						logger.info("waiting for " + sleepTime + " seconds.");
						TimeUnit.SECONDS.sleep(sleepTime);
					} catch (InterruptedException e) {
						throw new RuntimeException(e);
					}
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		if (success) {
			ExtentLogger.info("Expected HTTP status code <b>" + expectedStatusCode
					+ "</b> matched with the actual HTTP status code <b>" + RestHttpResponseHolder.getStatusCode()
					+ "</b> after <b>" + (actualRetry + 1) + "</b> retry.");
			logger.info("Expected HTTP status code " + expectedStatusCode + " matched with the actual HTTP status code "
					+ RestHttpResponseHolder.getStatusCode() + " after " + (actualRetry + 1) + " retry.");
		} else {
			ExtentLogger.error("Expected HTTP status code <b>" + expectedStatusCode
					+ "</b> didn't matched with the actual HTTP status code <b>"
					+ RestHttpResponseHolder.getStatusCode() + "</b> after <b>" + retryNumber + "</b> retry.");
			logger.error("Expected HTTP status code " + expectedStatusCode
					+ " didn't matched with the actual HTTP status code " + RestHttpResponseHolder.getStatusCode()
					+ " after " + retryNumber + " retry.");
			Assert.fail("Expected HTTP status code " + expectedStatusCode
					+ " didn't matched with the actual HTTP status code " + RestHttpResponseHolder.getStatusCode()
					+ " after " + retryNumber + " retry.");
		}

	}

	@SuppressWarnings("unused")
	private void retryBasedOnNode(int retryNumber, String restHttpMethod, String expectedNodeValue, int sleepTime, String nodePath, String urlType) {
		
		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")
				|| restHttpMethod.contains("DELETE")) {
			if (null != TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()) {
				ExtentLogger.info("Request Body : \n");

				ExtentLogger.info(MarkupHelper
						.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
				if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
						.equalsIgnoreCase("yes"))
					logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

			} else
				logger.info("Warning! You are passing Request Template as Empty.");
		}

		boolean success = false;
		String reponseNode = "";
		int actualRetry = 0;
		for (int i = 0; i < retryNumber; i++) {
			actualRetry = i;
			TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
			TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

			if (urlType.equalsIgnoreCase("endPoint")) {
				TestContext.getTestExecutionDataHolder()
						.setTestCaseHttpResponse(RestHttpHandlerObjectFactory.getHttpHandlerInstance()
								.getHttpResponseUsingHttpRestMethod(restHttpMethod,
										TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
										TestContext.getTestExecutionDataHolder().getEndPointURL(),
										TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext, entity,
										urlEncodedFormEntity));
			} else {
				TestContext.getTestExecutionDataHolder()
						.setTestCaseHttpResponse(RestHttpHandlerObjectFactory.getHttpHandlerInstance()
								.getHttpResponseUsingHttpRestMethod(restHttpMethod,
										TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
										TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl(),
										TestContext.getTestExecutionDataHolder().getHeadersMap(), localContext, entity,
										urlEncodedFormEntity));
			}

			nodePath = ParameterEvaluator.evaluateParameter(nodePath);
			expectedNodeValue = ParameterEvaluator.evaluateParameter(expectedNodeValue);

			TestContext.getTestExecutionDataHolder().setTestCaseAssertionNode(nodePath);
			TestContext.getTestExecutionDataHolder().setTestCaseAssertionNodeValue(expectedNodeValue);

			String messageFormat = TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat();
			if (messageFormat.equalsIgnoreCase("JSON")
					&& TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse().startsWith("{")) {
				try {
					reponseNode = JsonHandler.getNodeValue(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(), nodePath);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}else if (messageFormat.equalsIgnoreCase("SOAP") || messageFormat.equalsIgnoreCase("XML")) {
				try {
					reponseNode = XmlHandler.getNodeValue(XmlHandler.parseXmlResponseInStringFormat(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()), nodePath);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			if(reponseNode.equals(expectedNodeValue)){
				ExtentLogger.info("Expected node value <b>" + expectedNodeValue + "</b> matched with the actual node value <b>" + reponseNode + "</b> after " + (i + 1) + " retry.");
				logger.info("Expected node value " + expectedNodeValue + " matched with the actual node value " + reponseNode + " after " + (i + 1) + " retry.");
				success = true;
				break;
			}else{
				ExtentLogger.info("Expected node value <b>" + expectedNodeValue + "</b> didn't matched with the actual node value <b>" + reponseNode + "</b> after <b>" + (i + 1) + "</b> retry.");
				logger.info("Expected node value " + expectedNodeValue + " didn't matched with the actual node value " + reponseNode + " after " + (i + 1) + " retry.");
				try {
					logger.info("waiting for " + sleepTime+ " seconds.");
					TimeUnit.SECONDS.sleep(sleepTime);
				} catch (InterruptedException e) {
					throw new RuntimeException(e);
				}
			}
		}
		
		if(success){
			ExtentLogger.info("Expected node value <b>" + expectedNodeValue + "</b> matched with the actual node value <b>" + reponseNode + "</b> after <b>" + (actualRetry + 1) + "</b> retry.");
			logger.info("Expected node value " + expectedNodeValue + " matched with the actual node value " + reponseNode + " after " + (actualRetry + 1) + " retry.");
		}else {
			ExtentLogger.info("Expected node value <b>" + expectedNodeValue + "</b> didn't matched with the actual node value <b>" + reponseNode + "</b> after <b>" + retryNumber + "</b> retry.");
			logger.info("Expected node value " + expectedNodeValue + " didn't matched with the actual node value " + reponseNode + " after " + retryNumber + " retry.");
			Assert.fail("Expected node value " + expectedNodeValue + " didn't matched with the actual node value " + reponseNode + " after " + retryNumber + " retry.");
		}
	}
		
	private void uriBuilderBasedOnQueryParameterForBaseURL(String restHttpMethod) {
		
		ExtentLogger.info("REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("REST Method being executed :" + restHttpMethod);

		if (!TestExecutionDataHolder.getQueryParamertersMap().isEmpty()) {
			logger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());
			ExtentLogger.info("Query Parameters are : " + TestExecutionDataHolder.getQueryParamertersMap());

			try {
				if (null != TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl()) {
					uriBuilder = new URIBuilder(TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
				} else
					logger.error(
							"****** ERROR !!! 'application.base.url' is 'null' or not defined in environment specific property file");

			} catch (URISyntaxException e) {
				logger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify base uri in property file.");
				ExtentLogger.error(
						"****** ERROR !!! There's an issue while creating URIBuilder object. Please verify base uri in property file.");
				e.printStackTrace();
			}

			for (Map.Entry<String, String> entry : TestExecutionDataHolder.getQueryParamertersMap().entrySet())
				uriBuilder.setParameter(entry.getKey(), entry.getValue());

			TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(uriBuilder.toString());
		}
	}

	
}
