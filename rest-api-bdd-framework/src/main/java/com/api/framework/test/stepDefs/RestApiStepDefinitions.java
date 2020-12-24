package com.api.framework.test.stepDefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.api.framework.common.ParameterEvaluator;
import com.api.framework.common.PropertyHolder;
import com.api.framework.httpUtils.RestHttpHandlerObjectFactory;
import com.api.framework.httpUtils.RestHttpResponseHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.message.processor.IMessageProcessor;
import com.api.framework.message.processor.MessageProcessorFactory;
import com.api.framework.reporting.ExtentLogger;
import com.aventstack.extentreports.markuputils.MarkupHelper;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RestApiStepDefinitions {

	private static final Logger logger = LoggerFactory.getLogger(RestApiStepDefinitions.class);

	@Given("the user is verifying {string} service")
	public void the_user_wants_to_verify(String restService) {

		TestContext.getTestExecutionDataHolder().setRestService(restService);
	}

	@Given("Test Case id is {string}")
	public void test_Case_id_is(String testCaseID) {
		testCaseID = ParameterEvaluator.evaluateParameter(testCaseID);
		TestContext.getTestExecutionDataHolder().setTestCaseID(testCaseID);
		ExtentLogger
				.info("*********INFO : Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());
		logger.info("*********INFO : Test case ID is :" + TestContext.getTestExecutionDataHolder().getTestCaseID());

		String environment_name = PropertyHolder.testSuiteConfigurationsProperties.getProperty("environment.name");
		TestContext.getTestExecutionDataHolder().setTestCaseApplicationUrl(
				PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.base.url"));

		ExtentLogger.info("*********INFO : Environment is set as : " + environment_name);
		ExtentLogger.info("*********INFO : Application URL is : "
				+ TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());
		logger.info("*********INFO : Environment is set as : " + environment_name);
		logger.info("*********INFO : Application URL is : "
				+ TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl());

	}

	@When("the user gets {string} request template having name as {string}")
	public void the_user_gets_request_template_having_name_as(String messageFormat, String requestTemplateName) {

		requestTemplateName = ParameterEvaluator.evaluateParameter(requestTemplateName);
		TestContext.setRestApiStepDefinitionsInstance(this);

		TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
		IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
				.getMessageProcessorInstance(messageFormat);
		MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		TestContext.getTestExecutionDataHolder()
				.setTestCaseTemplateRequest(UtilityFunctions.getTemplateRequestFromReqPath(requestTemplateName,
						TestContext.getTestExecutionDataHolder().getTestCaseRequestFormat(),
						TestContext.getTestExecutionDataHolder().getTestCaseMessageName()));
	}

	@When("the user sets the value of request node {string} as {string}")
	public void the_user_sets_the_value_of_request_node_as(String requestNodeXpath, String requestNodeValue) {
		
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
		ExtentLogger.info("*********INFO : Key " + TestContext.getTestExecutionDataHolder().getTestCaseHeaderParameter()
				+ " Value " + TestContext.getTestExecutionDataHolder().getTestCaseHeaderValue() + " added to header");

		System.out.println("*********INFO : Key "
				+ TestContext.getTestExecutionDataHolder().getTestCaseHeaderParameter() + " Value "
				+ TestContext.getTestExecutionDataHolder().getTestCaseHeaderValue() + " added to header");
	}

	@When("the user sends the {string} request to base URI")
	public void the_user_sends_the_request_to_base_URI(String restHttpMethod) {

		ExtentLogger.info("*********INFO : REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("*********INFO : REST Method being executed :" + restHttpMethod);

		ExtentLogger.info("*********INFO : Request sent to Server : \n");
		ExtentLogger.info(
				MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

		TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
		TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getTestCaseApplicationUrl(),
						TestContext.getTestExecutionDataHolder().getHeadersMap()));
		
		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());

		ExtentLogger.info("*********INFO : Response received from Server : \n");
		ExtentLogger
				.info(MarkupHelper.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse()));
		logger.info(TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse());
	}

	@When("the user sends the {string} request to endpoint URI {string}")
	public void the_user_sends_the_request_to_endpoint_URI(String restHttpMethod, String endPoint) {
		
		ExtentLogger.info("*********INFO : REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("*********INFO : REST Method being executed :" + restHttpMethod);

		endPoint = ParameterEvaluator.evaluateEndpointUri(endPoint);

		TestContext.getTestExecutionDataHolder()
				.setEndPointURL(PropertyHolder.testSuiteConfigurationsProperties.getProperty("application.endpoint.uri")
						+ "/" + TestContext.getTestExecutionDataHolder().getRestService() + endPoint);

		ExtentLogger.info("*********INFO : REST API request will be sent to <b> End point URL </b> :"
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());
		logger.info("*********INFO : REST API request will be sent to End point URL : "
				+ TestContext.getTestExecutionDataHolder().getEndPointURL());

		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")) {
			ExtentLogger.info("*********INFO : Request sent to Server : \n");
			ExtentLogger.info(MarkupHelper
					.createCodeBlock(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest()));
			logger.info(TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest());
		}

		TestContext.getTestExecutionDataHolder().setTestCaseResponseHolder(new RestHttpResponseHolder());
		TestContext.setRestHttpResponseHolder(new RestHttpResponseHolder());

		TestContext.getTestExecutionDataHolder().setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						TestContext.getTestExecutionDataHolder().getTestCaseTemplateRequest(),
						TestContext.getTestExecutionDataHolder().getEndPointURL(),
						TestContext.getTestExecutionDataHolder().getHeadersMap()));

		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance()
					.getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			TestContext.getTestExecutionDataHolder().setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
					.getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		ExtentLogger.info("*********INFO : Response received from Server : \n");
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
			ExtentLogger.info(
					"*********INFO : Status code is matching with expected status code - " + actualStatusCode + ".");
			logger.info(
					"*********INFO : Status code is matching with expected status code - " + actualStatusCode + ".");
		} else {
			ExtentLogger.error(
					"*********ERROR : Status code is NOT matching with expected status code - actualStatusCode : "
							+ actualStatusCode + " expectedStatusCode : " + expectedStatusCode + "!!!");
			logger.error("*********ERROR : Status code is NOT matching with expected status code - actualStatusCode : "
					+ actualStatusCode + " expectedStatusCode : " + expectedStatusCode + "!!!");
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
	public void the_user_creates_proceding_sibling_with_name_to_request_node_as(String nodeName, String requestNodeXpath) {
		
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
	public void the_user_creates_following_sibling_with_name_to_request_node_as(String nodeName, String requestNodeXpath) {
		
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
		String formattedRegex = "<<<REGEX_"+regex+">>>";
		assertionNodeXpath = ParameterEvaluator.evaluateParameter(assertionNodeXpath);
		
		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNode(assertionNodeXpath);
		TestContext.getTestExecutionDataHolder().setTestCaseAssertionNodeValue(formattedRegex);

		MessageProcessorFactory.getIMessageProcessorTypeInstance().applyAssertionsOnTestResponse(
				TestContext.getTestExecutionDataHolder().getTestCaseHttpResponse(),
				TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNode(),
				TestContext.getTestExecutionDataHolder().getTestCaseAssertionNodeValue());
	}

}
