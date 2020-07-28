package com.api.framework.test.stepDefs;

import java.util.List;

import org.apache.http.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import com.api.framework.common.PropertyHolder;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.httpUtils.RestHttpHandlerObjectFactory;
import com.api.framework.httpUtils.RestHttpResponseHolder;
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
	private TestExecutionDataHolder testExecutionDataHolder = new TestExecutionDataHolder();
	private ThreadLocal<RestHttpResponseHolder> restHttpResponseHolder = new ThreadLocal<RestHttpResponseHolder>();

	@Given("the user is verifying {string} service")
	public void the_user_wants_to_verify(String restService) {

		testExecutionDataHolder.setRestService(restService);
	}

	@Given("Test Case id is {string}")
	public void test_Case_id_is(String testCaseID) {

		testExecutionDataHolder.setTestCaseID(testCaseID);
		ExtentLogger.info("*********INFO : Test case ID is :" + testExecutionDataHolder.getTestCaseID());
		logger.info("*********INFO : Test case ID is :" + testExecutionDataHolder.getTestCaseID());

		String ENVIRONMENT = PropertyHolder.generalProperties.getProperty("ENVIRONMENT");
		testExecutionDataHolder.setTestCaseApplicationUrl(
				PropertyHolder.generalProperties.getProperty(ENVIRONMENT + "_application.base.url"));

		ExtentLogger.info("*********INFO : Environment is set as : " + ENVIRONMENT);
		ExtentLogger
				.info("*********INFO : Application URL is : " + testExecutionDataHolder.getTestCaseApplicationUrl());
		logger.info("*********INFO : Environment is set as : " + ENVIRONMENT);
		logger.info("*********INFO : Application URL is : " + testExecutionDataHolder.getTestCaseApplicationUrl());

	}

	@When("the user gets {string} request template having name as {string}")
	public void the_user_gets_request_template_having_name_as(String messageFormat, String requestTemplateName) {

		testExecutionDataHolder.setTestCaseRequestFormat(messageFormat);
		IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
				.getMessageProcessorInstance(messageFormat);
		MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		testExecutionDataHolder.setTestCaseTemplateRequest(UtilityFunctions.getTemplateRequestFromReqPath(
				requestTemplateName, testExecutionDataHolder.getTestCaseRequestFormat(),
				testExecutionDataHolder.getTestCaseMessageName()));
	}

	@When("the user sets the value of request node {string} as {string}")
	public void the_user_sets_the_value_of_request_node_as(String requestNodeXpath, String requestNodeValue) {

		testExecutionDataHolder.setTestCasePreProcessNode(requestNodeXpath);
		testExecutionDataHolder.setTestCasePreProcessValue(requestNodeValue);
		testExecutionDataHolder.setTestCaseTemplateRequest(MessageProcessorFactory.getIMessageProcessorTypeInstance()
				.applyPreProcessOnTestRequest(testExecutionDataHolder.getTestCaseTemplateRequest(),
						testExecutionDataHolder.getTestCaseResponseValueMap(),
						testExecutionDataHolder.getTestCasePreProcessNode(),
						testExecutionDataHolder.getTestCasePreProcessValue()));
	}

	@When("the user sets the request header parameter {string} as {string}")
	public void the_user_sets_the_request_header_parameter_as(String headerKey, String headerValue) {
		testExecutionDataHolder.setTestCaseHeaderParameter(headerKey);
		testExecutionDataHolder.setTestCaseHeaderValue(headerValue);
		testExecutionDataHolder.setHeadersMap(testExecutionDataHolder.getTestCaseHeaderParameter(),
				testExecutionDataHolder.getTestCaseHeaderValue());
		ExtentLogger.info("*********INFO : Key " + testExecutionDataHolder.getTestCaseHeaderParameter() + " Value "
				+ testExecutionDataHolder.getTestCaseHeaderValue() + " added to header");
	}

	@When("the user sends the {string} request to base URI")
	public void the_user_sends_the_request_to_base_URI(String restHttpMethod) {

		ExtentLogger.info("*********INFO : REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("*********INFO : REST Method being executed :" + restHttpMethod);

		ExtentLogger.info("*********INFO : Request sent to Server : \n");
		ExtentLogger.info(MarkupHelper.createCodeBlock(testExecutionDataHolder.getTestCaseTemplateRequest()));
		logger.info(testExecutionDataHolder.getTestCaseTemplateRequest());

		testExecutionDataHolder.setTestCaseResponseHolder(new RestHttpResponseHolder());
		restHttpResponseHolder.set(new RestHttpResponseHolder());

		testExecutionDataHolder.setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						testExecutionDataHolder.getTestCaseTemplateRequest(),
						testExecutionDataHolder.getTestCaseApplicationUrl(), testExecutionDataHolder.getHeadersMap()));

		ExtentLogger.info("*********INFO : Response received from Server : \n");
		ExtentLogger.info(MarkupHelper.createCodeBlock(testExecutionDataHolder.getTestCaseHttpResponse()));
		logger.info(testExecutionDataHolder.getTestCaseHttpResponse());
	}

	@When("the user sends the {string} request to endpoint URI {string}")
	public void the_user_sends_the_request_to_endpoint_URI(String restHttpMethod, String endPoint) {
		ExtentLogger.info("*********INFO : REST Method being executed :<b>" + restHttpMethod + "</b>");
		logger.info("*********INFO : REST Method being executed :" + restHttpMethod);

		if (null != endPoint && endPoint.contains("<<<")) {
			List<String> endPointParameters = UtilityFunctions.findAllByRegEx("<<<\\w+>>>", endPoint);
			for (String endPointParameter : endPointParameters) {
				String strEndPointValue = testExecutionDataHolder.getTestCaseResponseValueMap()
						.get(endPointParameter.replaceAll(">>>", "").replaceAll("<<<", ""));
				endPoint = endPoint.replaceAll(endPointParameter, strEndPointValue);
			}
		}

		testExecutionDataHolder.setEndPointURL(PropertyHolder.generalProperties.getProperty("application.endpoint.uri")
				+ "/" + testExecutionDataHolder.getRestService() + endPoint);

		ExtentLogger.info("*********INFO : REST API request will be sent to <b> End point URL </b> :"
				+ testExecutionDataHolder.getEndPointURL());
		logger.info("*********INFO : REST API request will be sent to End point URL : "
				+ testExecutionDataHolder.getEndPointURL());

		if (restHttpMethod.contains("POST") || restHttpMethod.contains("PUT") || restHttpMethod.contains("PATCH")) {
			ExtentLogger.info("*********INFO : Request sent to Server : \n");
			ExtentLogger.info(MarkupHelper.createCodeBlock(testExecutionDataHolder.getTestCaseTemplateRequest()));
			logger.info(testExecutionDataHolder.getTestCaseTemplateRequest());
		}

		testExecutionDataHolder.setTestCaseResponseHolder(new RestHttpResponseHolder());
		restHttpResponseHolder.set(new RestHttpResponseHolder());

		testExecutionDataHolder.setTestCaseHttpResponse(
				RestHttpHandlerObjectFactory.getHttpHandlerInstance().getHttpResponseUsingHttpRestMethod(restHttpMethod,
						testExecutionDataHolder.getTestCaseTemplateRequest(), testExecutionDataHolder.getEndPointURL(),
						testExecutionDataHolder.getHeadersMap()));

		if (MessageProcessorFactory.getIMessageProcessorTypeInstance() == null) {
			String messageFormat = RestHttpHandlerObjectFactory.getHttpHandlerInstance()
					.getMessageFormatFromHttpResponseContentType(RestHttpResponseHolder.getCloseableHttpResponse());
			testExecutionDataHolder.setTestCaseRequestFormat(messageFormat);
			IMessageProcessor iMessageProcessor = MessageProcessorFactory.getMessageProcessor()
					.getMessageProcessorInstance(messageFormat);
			MessageProcessorFactory.setIMessageProcessorTypeInstance(iMessageProcessor);
		}

		ExtentLogger.info("*********INFO : Response received from Server : \n");
		ExtentLogger.info(MarkupHelper.createCodeBlock(testExecutionDataHolder.getTestCaseHttpResponse()));
		logger.info(testExecutionDataHolder.getTestCaseHttpResponse());
	}

	@When("the user stores response node {string} value in property {string}")
	public void the_user_stores_response_node_value_in_property(String postProcessNodeXpath,
			String variableNameToStore) {

		testExecutionDataHolder.setTestCaseResponseValueMap(MessageProcessorFactory.getIMessageProcessorTypeInstance()
				.applyPostProcessOnTestResponse(testExecutionDataHolder.getTestCaseHttpResponse(),
						testExecutionDataHolder.getTestCaseResponseValueMap(), postProcessNodeXpath,
						variableNameToStore));
	}

	@Then("the user verifies response value of node {string} as {string}")
	public void the_user_verifies_response_value_of_node_as(String assertionNodeXpath, String assertionValue) {

		testExecutionDataHolder.setTestCaseAssertionNode(assertionNodeXpath);
		testExecutionDataHolder.setTestCaseAssertionNodeValue(assertionValue);

		MessageProcessorFactory.getIMessageProcessorTypeInstance().applyAssertionsOnTestResponse(
				testExecutionDataHolder.getTestCaseHttpResponse(),
				testExecutionDataHolder.getTestCaseResponseValueMap(),
				testExecutionDataHolder.getTestCaseAssertionNode(),
				testExecutionDataHolder.getTestCaseAssertionNodeValue());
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
}
