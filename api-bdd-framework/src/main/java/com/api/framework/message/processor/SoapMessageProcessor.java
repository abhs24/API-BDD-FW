package com.api.framework.message.processor;

import java.util.Map;

import org.dom4j.Document;
import org.testng.Assert;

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
	 * @param strRequest - SOAP/XML Request
	 * @param preProcessNode - xpath of XML Mode to be updated
	 * @param preProcessValue - Value to be updated
	 * @return updatedRequestAfterPreProcess - as String
	 */
	@Override
	public String applyPreProcessModifyNodeValueInRequest(String strRequest, String preProcessNode, String preProcessValue) {

		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNode;
		valueToBeUpdated = preProcessValue;
		XmlFunctions.preProcessXml(reqDocObject, preProcessNodeXpath, valueToBeUpdated);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}

	/**
	 * This method stores the the value of node in the Response and
	 * stores it in a map and then returns the updated map.
	 * 
	 * @param strResponse - SOAP/XML Response
	 * @param testCaseLevelPropertyMap - Map for storing test case level properties
	 * @param postProcessNode - Xpath of node to be processed
	 * @param postProcessValue - Node Value
	 * @return testCaseLevelPropertyMap - Updated testCaseLevelPropertyMap
	 */
	@Override
	public Map<String, String> applyPostProcessOnTestResponse(String strResponse,
			Map<String, String> testCaseLevelPropertyMap, String postProcessNode, String postProcessValue) {

		try {
			resDocObject = XmlHandler.parseXmlResponseInStringFormat(strResponse);
			postProcessNodeXpath = postProcessNode;
			valueToBeStored = XmlFunctions.postProcessXml(resDocObject, postProcessNodeXpath);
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
	 * @param strResponse - SOAP/XML Response in String format
	 * @param testCaseLevelPropertyMap - Map to store test case level properties
	 * @param assertionNode - Xpath of the node where to apply assertions
	 * @param assertionValue - Assertion value
	 * @return testResultFlag - Boolean flag with result of assertion
	 */
	@Override
	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testCaseLevelPropertyMap,
			String assertionNode, String assertionValue) {

		boolean testResultFlag = false;
		Document resDocObject = XmlHandler.parseXmlResponseInStringFormat(strResponse);
		assertionNodeXpath = assertionNode;
		valueToBeCompared = assertionValue;

		if(null!=testCaseLevelPropertyMap.get(valueToBeCompared))
			valueToBeCompared = testCaseLevelPropertyMap.get(valueToBeCompared);
		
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
	
	@Override
	public String applyPreProcessAddMultipleChildNodesInRequest(String strRequest, String preProcessNodePath, String childXml) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		String updatedRequestAfterPreProcess = "";
		preProcessNodeXpath = preProcessNodePath;
		nameOfNode = childXml;
		XmlFunctions.addMultipleChildNodeInRequestXml(reqDocObject, preProcessNodeXpath, nameOfNode);
		updatedRequestAfterPreProcess = reqDocObject.asXML();
		return updatedRequestAfterPreProcess;
	}
	
	@Override
	public boolean verifyPresenceOfNodeInTestRequest(String strRequest, String preProcessNodePath) {
		Document reqDocObject = XmlHandler.parseXmlRequestInStringFormat(strRequest);
		boolean testResultFlag = false;
		preProcessNodeXpath = preProcessNodePath;

		testResultFlag = XmlFunctions.verifyPresenceOfNodeInXMLRequest(reqDocObject, preProcessNodeXpath);
		return testResultFlag;
	}
	
	@Override
	public boolean verifyPresenceOfNodeInTestResponse(String strResponse, String assertionNode) {
		Document resDocObject = XmlHandler.parseXmlResponseInStringFormat(strResponse);
		boolean testResultFlag = false;
		assertionNodeXpath = assertionNode;
		testResultFlag = XmlFunctions.verifyPresenceOfNodeInXMLResponse(resDocObject, assertionNodeXpath);
		
		if (testResultFlag) {
			// CustomApiLogger.logInfo("*********INFO :Test Case passed successfully !!!");
		} else {
			ExtentLogger.fail("Test Case Failed due to assertion value mismatch !!!");
			Assert.fail("!!! Test Case Failed");
		}
		return testResultFlag;
	}

}
