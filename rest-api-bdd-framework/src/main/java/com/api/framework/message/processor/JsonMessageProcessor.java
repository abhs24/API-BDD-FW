package com.api.framework.message.processor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.dom4j.Document;
import org.testng.Assert;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.jsonUtils.JsonFunctions;
import com.api.framework.jsonUtils.JsonHandler;
import com.api.framework.reporting.ExtentLogger;
import com.api.framework.xmlUtils.XmlHandler;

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
	 * @param String      strRequest
	 * @param Map<String, String> testResponseValueMap
	 * @param String      preProcessNode
	 * @param String      preProcessValue
	 * @return String updatedReuestAfterPreProcess
	 */
	@Override

	public String applyPreProcessModifyNodeValueInRequest(String strRequest, Map<String, String> testResponseValueMap,
			String preProcessNode, String preProcessValue) {

		String updatedReuestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNode;
		valueToBeUpdated = preProcessValue;
		String preProcessOperation = "default";

		Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();
		keyWordsSwitchCasesMap.put("RES_", "Use Previous Step Response Value");
		keyWordsSwitchCasesMap.put("<<<RANDOM_NUMBER", "Generate RANDOM Value");
		keyWordsSwitchCasesMap.put("REQ-RANDOM", "Use RANDOM Value");
		keyWordsSwitchCasesMap.put("REQ-UUID", "Use UUID Value");
		keyWordsSwitchCasesMap.put("SysDate", "Use Sysdate");
		keyWordsSwitchCasesMap.put("REQ-SysDate", "Use Previous Step Sysdate value");
		keyWordsSwitchCasesMap.put("<<<UUID_STRING", "Generate UUID Value");

		for (String keyword : keyWordsSwitchCasesMap.keySet()) {
			if (valueToBeUpdated.contains(keyword)) {
				preProcessOperation = keyWordsSwitchCasesMap.get(keyword);
				break;
			}
		}

		switch (preProcessOperation) {

		case "Use Previous Step Response Value":
			if (valueToBeUpdated.contains("&")) {
				String tempString[] = valueToBeUpdated.split("&");
				valueToBeUpdated = tempString[0] + testResponseValueMap.get(tempString[1]);
			} else {
				valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			}
			break;

		case "Generate RANDOM Value":
			valueToBeUpdated = UtilityFunctions.generateUniqueValue(valueToBeUpdated);
			String[] splitXpathNodes = preProcessNodeXpath.split("\\.");
			String nodeName = splitXpathNodes[splitXpathNodes.length - 1];
			testResponseValueMap.put("REQ-RANDOM_" + nodeName, valueToBeUpdated);
			break;

		case "Use RANDOM Value":
			valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			break;

		case "Use UUID Value":
			valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			break;

		case "Use Sysdate":
			valueToBeUpdated = UtilityFunctions.getDateValue(valueToBeUpdated);
			String[] splitXpathNodes1 = preProcessNodeXpath.split("\\.");
			String nodeName1 = splitXpathNodes1[splitXpathNodes1.length - 1];
			testResponseValueMap.put("REQ-SysDate_" + nodeName1, valueToBeUpdated);
			break;

		case "Use Previous Step Sysdate value":
			valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			break;

		case "Generate UUID Value":
			valueToBeUpdated = UtilityFunctions.generateUUIDValue();
			String[] splitJsonXpathNodes = preProcessNodeXpath.split("\\.");
			String jsonNodeName = splitJsonXpathNodes[splitJsonXpathNodes.length - 1];
			testResponseValueMap.put("REQ-UUID_" + jsonNodeName, valueToBeUpdated);
			break;

		case "default":
			// CustomApiLogger.logInfo("*********INFO : Pre-Process Value is applied to Node
			// without any change.");
			updatedReuestAfterPreProcess = JsonFunctions.preProcessJson(strRequest, preProcessNodeXpath,
					valueToBeUpdated);
			return updatedReuestAfterPreProcess;
		}
		updatedReuestAfterPreProcess = JsonFunctions.preProcessJson(strRequest, preProcessNodeXpath, valueToBeUpdated);
		// CustomApiLogger.logInfo("*********INFO :
		// valueToBeUpdated---->"+valueToBeUpdated);
		return updatedReuestAfterPreProcess;
	}

	/**
	 * This method stores the the value of XML Request node in the Response and
	 * stores it in a map and then returns the updated map.
	 * 
	 * @param String      strResponse
	 * @param Map<String, String> testResponseValueMap
	 * @param String      postProcessNode
	 * @param String      postProcessValue
	 * @return Map<String, String> testResponseValueMap
	 */
	@Override
	public Map<String, String> applyPostProcessOnTestResponse(String strResponse,
			Map<String, String> testResponseValueMap, String postProcessNode, String postProcessValue) {

		try {
			postProcessNodeXpath = postProcessNode;
			valueToBeStored = JsonFunctions.postProcessJson(strResponse, postProcessNodeXpath);
			testResponseValueMap.put(postProcessValue, valueToBeStored);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return testResponseValueMap;
	}

	/**
	 * This method verifies Response node values based on the keyword provided in
	 * the preProcess value, and if no keyword give, will apply value as it is.
	 * 
	 * @param String      strRequest
	 * @param Map<String, String> testResponseValueMap
	 * @param String      preProcessNode
	 * @param String      preProcessValue
	 * @return String updatedReuestAfterPreProcess
	 */
	@Override
	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testResponseValueMap,
			String assertionNode, String assertionValue) {

		boolean testResultFlag = false;
		assertionNodeXpath = assertionNode;
		valueToBeCompared = assertionValue;

		if (assertionNode.contains("<<<")) {
			List<String> parameters = UtilityFunctions.findAllByRegEx("<<<(.*)?>>>", assertionNode);
			for (String param : parameters) {
				assertionNodeXpath = assertionNodeXpath.replaceAll(param,
						testResponseValueMap.get(param.replaceAll(">>>", "").replaceAll("<<<", "")));
			}
		}

		valueToBeCompared = getComparedValues(assertionValue, testResponseValueMap);
		testResultFlag = JsonFunctions.compareEqualsJson(strResponse, assertionNodeXpath, valueToBeCompared);

		if (testResultFlag) {
			// CustomApiLogger.logInfo("*********INFO :Test Case passed sucessfully !!!");
		} else {
			ExtentLogger.fail("*********ERROR : Test Case Failed due to assertion value mismatch !!!");
			Assert.fail("*********ERROR : Test Case Failed !!!");
		}
		return testResultFlag;
	}

	private String getComparedValues(String assertionValue, Map<String, String> testResponseValueMap) {
		valueToBeCompared = assertionValue;
		Stream.of(assertionValue.split("\\|\\|")).forEach(p -> {
			String value = p.trim();

			String assertionOperation = "default";

			Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();
			keyWordsSwitchCasesMap.put("RES_", "Verify Previous Step stored Response Value");
			keyWordsSwitchCasesMap.put("REQ-RANDOM_", "Verify Randomly Generated Value");
			keyWordsSwitchCasesMap.put("REQ-SysDate", "Verify Previous Step stored Date Value");
			keyWordsSwitchCasesMap.put("REQ-UUID_", "Verify UUID Generated Value");

			for (String keyword : keyWordsSwitchCasesMap.keySet()) {
				if (value.contains(keyword)) {
					assertionOperation = keyWordsSwitchCasesMap.get(keyword);
					break;
				}
			}
			switch (assertionOperation) {
			case "Verify Previous Step stored Response Value":
				valueToBeCompared = valueToBeCompared.replaceAll(value, testResponseValueMap.get(value));
				break;
			case "Verify Randomly Generated Value":
				valueToBeCompared = valueToBeCompared.replaceAll(value, testResponseValueMap.get(value));
				break;
			case "Verify Previous Step stored Date Value":
				valueToBeCompared = valueToBeCompared.replaceAll(value, testResponseValueMap.get(value));
				break;
			case "Verify UUID Generated Value":
				valueToBeCompared = valueToBeCompared.replaceAll(value, testResponseValueMap.get(value));
				break;
			case "default":
				break;
			}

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
}
