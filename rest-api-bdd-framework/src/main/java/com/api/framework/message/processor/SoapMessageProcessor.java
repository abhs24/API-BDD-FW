package com.api.framework.message.processor;

import java.util.HashMap;
import java.util.Map;
import org.dom4j.Document;
import org.testng.Assert;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.reporting.ExtentLogger;
import com.api.framework.xmlUtils.XmlFunctions;
import com.api.framework.xmlUtils.XmlHandler;

public class SoapMessageProcessor implements IMessageProcessor {

	private String postProcessNodeXpath;
	private String valueToBeStored;
	private String preProcessNodeXpath;
	private String valueToBeUpdated;
	private String assertionNodeXpath;
	private String valueToBeCompared;
	private String nameOfNode;
	private Document resDocObject;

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

		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedReuestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNode;
		valueToBeUpdated = preProcessValue;
		String preProcessOperation = "default";

		Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();
		keyWordsSwitchCasesMap.put("RES_", "Use Previous Step Response Value");
		keyWordsSwitchCasesMap.put("<<<RANDOM_NUMBER", "Generate RANDOM Value");
		keyWordsSwitchCasesMap.put("REQ-RANDOM", "Use RANDOM Value");
		keyWordsSwitchCasesMap.put("SysDate", "Use Sysdate");
		keyWordsSwitchCasesMap.put("REQ-SysDate", "Use Previous Step Sysdate value");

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
			String[] splitXpathNodes = preProcessNodeXpath.replace("//", "/").split("/");
			String nodeName = splitXpathNodes[splitXpathNodes.length - 1];
			testResponseValueMap.put("REQ-RANDOM_" + nodeName, valueToBeUpdated);
			break;

		case "Use RANDOM Value":
			valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			break;

		case "Use Sysdate":
			valueToBeUpdated = UtilityFunctions.getDateValue(valueToBeUpdated);
			String[] splitXpathNodes1 = preProcessNodeXpath.replace("//", "/").split("/");
			String nodeName1 = splitXpathNodes1[splitXpathNodes1.length - 1];
			testResponseValueMap.put("REQ-SysDate_" + nodeName1, valueToBeUpdated);
			break;

		case "Use Previous Step Sysdate value":
			valueToBeUpdated = testResponseValueMap.get(valueToBeUpdated);
			break;

		case "default":
			XmlFunctions.preProcessXml(reqDocObject, preProcessNodeXpath, valueToBeUpdated);
			return reqDocObject.asXML();
		}
		XmlFunctions.preProcessXml(reqDocObject, preProcessNodeXpath, valueToBeUpdated);
		updatedReuestAfterPreProcess = reqDocObject.asXML();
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
			resDocObject = XmlHandler.parseXmlResponseInStringFormat(strResponse);
			postProcessNodeXpath = postProcessNode;
			valueToBeStored = XmlFunctions.postProcessXml(resDocObject, postProcessNodeXpath);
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
		Document resDocObject = XmlHandler.parseXmlResponseInStringFormat(strResponse);
		assertionNodeXpath = assertionNode;
		valueToBeCompared = assertionValue;

		String assertionOperation = "default";

		Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();
		keyWordsSwitchCasesMap.put("RES_", "Verify Previous Step stored Response Value");
		keyWordsSwitchCasesMap.put("REQ-RANDOM_", "Verify Randomly Generated Value");
		keyWordsSwitchCasesMap.put("REQ-SysDate", "Verify Previous Step stored Date Value");

		for (String keyword : keyWordsSwitchCasesMap.keySet()) {
			if (valueToBeCompared.contains(keyword)) {
				assertionOperation = keyWordsSwitchCasesMap.get(keyword);
				break;
			}
		}
		switch (assertionOperation) {
		case "Verify Previous Step stored Response Value":
			valueToBeCompared = testResponseValueMap.get(valueToBeCompared);
			break;
		case "Verify Randomly Generated Value":
			valueToBeCompared = testResponseValueMap.get(valueToBeCompared);
			break;
		case "Verify Previous Step stored Date Value":
			valueToBeCompared = testResponseValueMap.get(valueToBeCompared);
			break;
		case "default":
			break;
		}
		testResultFlag = XmlFunctions.compareEqualsXml(resDocObject, assertionNodeXpath, valueToBeCompared);

		if (testResultFlag) {
		} else {
			ExtentLogger.fail("*********ERROR : Test Case Failed due to assertion value mismatch !!!");
			Assert.fail("*********ERROR : Test Case Failed !!!");
		}
		return testResultFlag;
	}

	@Override
	public String applyPreProcessDeleteNodeInRequest(String strRequest, String preProcessNodePath) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		XmlFunctions.deleteNodeInRequestXml(reqDocObject, preProcessNodeXpath);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}
	
	@Override
	public String applyPreProcessAddPrecedingNodeInRequest(String strRequest, String preProcessNodePath,
			String nodeName) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		XmlFunctions.addPrecedingNodeInRequestXml(reqDocObject, preProcessNodeXpath, nameOfNode);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}

	@Override
	public String applyPreProcessAddFollowingNodeInRequest(String strRequest, String preProcessNodePath,
			String nodeName) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		XmlFunctions.addFollowingNodeInRequestXml(reqDocObject, preProcessNodeXpath, nameOfNode);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}

	@Override
	public String applyPreProcessAddChildNodeInRequest(String strRequest, String preProcessNodePath, String nodeName) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = nodeName;
		XmlFunctions.addChildNodeInRequestXml(reqDocObject, preProcessNodeXpath, nameOfNode);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}

}
