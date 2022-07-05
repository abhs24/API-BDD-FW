package com.api.framework.message.processor;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.testng.Assert;

import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.jsonUtils.JsonFunctions;
import com.api.framework.jsonUtils.JsonHandler;
import com.api.framework.reporting.ExtentLogger;

public class JsonMessageProcessor implements IMessageProcessor {

	private String postProcessNodeXpath;
	private String valueToBeStored;
	private String preProcessNodeXpath;
	private String valueToBeUpdated;
	private String assertionNodeXpath;
	private String valueToBeCompared;
	private String nameOfNode;

	/**
	 * This method applies updated value to request node based on the keyword
	 * provided in the preProcess value, and if no keyword provided, it applies the
	 * same value and return the pre-processed request in string format
	 * 
	 * @param strRequest - Json Request
	 * @param preProcessNode - xpath of JsonNode to be updated
	 * @param preProcessValue - Value to be updated
	 * @return updatedRequestAfterPreProcess - as String
	 */
	@Override
	public String applyPreProcessModifyNodeValueInRequest(String strRequest, String preProcessNode, String preProcessValue) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNode;
		valueToBeUpdated = preProcessValue;
		updatedRequestAfterPreProcess = JsonFunctions.preProcessJson(strRequest, preProcessNodeXpath, valueToBeUpdated);
		return updatedRequestAfterPreProcess;
	}

	/**
	 * This method stores the the value of JSON Request node in the Response and
	 * stores it in a map and then returns the updated map.
	 * 
	 * @param strResponse - Json Response
	 * @param testCaseLevelPropertyMap - Map for storing test case level properties
	 * @param postProcessNode - Xpath of node to be processed
	 * @param postProcessValue - Node Value
	 * @return testCaseLevelPropertyMap - Updated testCaseLevelPropertyMap
	 */
	@Override
	public Map<String, String> applyPostProcessOnTestResponse(String strResponse,
			Map<String, String> testCaseLevelPropertyMap, String postProcessNode, String postProcessValue) {

		try {
			postProcessNodeXpath = postProcessNode;
			valueToBeStored = JsonFunctions.postProcessJson(strResponse, postProcessNodeXpath);
			testCaseLevelPropertyMap.put(postProcessValue, valueToBeStored);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return testCaseLevelPropertyMap;
	}

	/**
	 * This method verifies Response node values based on the keyword provided in
	 * the preProcess value, and if no keyword give, will apply value as it is.
	 * 
	 * @param strResponse - Json Response in String format
	 * @param testCaseLevelPropertyMap - Map to store test case level properties
	 * @param assertionNode - Xpath of the node where to apply assertions
	 * @param assertionValue - Assertion value
	 * @return testResultFlag - Boolean flag with result of assertion
	 */
	@Override
	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testCaseLevelPropertyMap,
			String assertionNode, String assertionValue) {

		boolean testResultFlag = false;
		assertionNodeXpath = assertionNode;
		valueToBeCompared = assertionValue;

		if (assertionNode.contains("<<<")) {
			List<String> parameters = UtilityFunctions.findAllByRegEx("<<<(.*)?>>>", assertionNode);
			for (String param : parameters) {
				assertionNodeXpath = assertionNodeXpath.replaceAll(param,
						testCaseLevelPropertyMap.get(param.replaceAll(">>>", "").replaceAll("<<<", "")));
			}
		}

		valueToBeCompared = getComparedValues(assertionValue, testCaseLevelPropertyMap);
		testResultFlag = JsonFunctions.compareEqualsJson(strResponse, assertionNodeXpath, valueToBeCompared);
		
		if (testResultFlag) {
			// CustomApiLogger.logInfo("*********INFO :Test Case passed successfully !!!");
		} else {
			ExtentLogger.fail("Test Case Failed due to assertion value mismatch !!!");
			Assert.fail("!!! Test Case Failed");
		}
		return testResultFlag;
	}

	private String getComparedValues(String assertionValue, Map<String, String> testCaseLevelPropertyMap) {
		valueToBeCompared = assertionValue;
		Stream.of(assertionValue.split("\\|\\|")).forEach(p -> {
			String value = p.trim();
			if(null!=testCaseLevelPropertyMap.get(value))
			valueToBeCompared = valueToBeCompared.replaceAll(value, testCaseLevelPropertyMap.get(value));
		});
		return valueToBeCompared;
	}

	@Override
	public String applyPreProcessDeleteNodeInRequest(String strRequest, String preProcessNodePath) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		updatedRequestAfterPreProcess = JsonFunctions.deleteNodeInRequestJson(strRequest, preProcessNodeXpath);
		return updatedRequestAfterPreProcess;
	}

	@Override
	public String applyPreProcessAddPrecedingNodeInRequest(String strRequest, String preProcessNodePath,
			String nodeName) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		updatedRequestAfterPreProcess = JsonFunctions.addPrecedingNodeInRequestJson(strRequest, preProcessNodeXpath,
				nameOfNode);
		return updatedRequestAfterPreProcess;
	}

	@Override
	public String applyPreProcessAddFollowingNodeInRequest(String strRequest, String preProcessNodePath,
			String nodeName) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		updatedRequestAfterPreProcess = JsonFunctions.addFollowingNodeInRequestJson(strRequest, preProcessNodeXpath,
				nameOfNode);
		return updatedRequestAfterPreProcess;
	}

	@Override
	public String applyPreProcessAddChildNodeInRequest(String strRequest, String preProcessNodePath, String nodeName) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		updatedRequestAfterPreProcess = JsonFunctions.addChildNodeInRequestJson(strRequest, preProcessNodeXpath,
				nameOfNode);
		return updatedRequestAfterPreProcess;
	}
	
	@Override
	public String applyPreProcessAddMultipleChildNodesInRequest(String strRequest, String preProcessNodePath, String nodeName) {
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		updatedRequestAfterPreProcess = JsonFunctions.addChildNodeInRequestJson(strRequest, preProcessNodeXpath,
				nameOfNode);
		return updatedRequestAfterPreProcess;
	}
	
	@Override
	public boolean verifyPresenceOfNodeInTestRequest(String strRequest, String preProcessNodePath) {
		boolean testResultFlag = false;
		preProcessNodeXpath = preProcessNodePath;

		testResultFlag = JsonFunctions.verifyPresenceOfNodeInJsonRequest(strRequest, preProcessNodeXpath);
		return testResultFlag;
	}
	
	@Override
	public boolean verifyPresenceOfNodeInTestResponse(String strResponse, String assertionNode) {
		boolean testResultFlag = false;
		assertionNodeXpath = assertionNode;
		testResultFlag = JsonFunctions.verifyPresenceOfNodeInJsonResponse(strResponse, assertionNodeXpath);
		
		if (testResultFlag) {
			// CustomApiLogger.logInfo("*********INFO :Test Case passed successfully !!!");
		} else {
			ExtentLogger.fail("Test Case Failed due to assertion value mismatch !!!");
			Assert.fail("!!! Test Case Failed");
		}
		return testResultFlag;
	}
	
}
