package com.api.framework.jsonUtils;

public class JsonFunctions extends JsonHandler {

	public static String preProcessJson(String strJsonRequest, String xpathOfJsonNode, String newValue) {

		String updatedJsonRequest = updateJsonNodeValue(strJsonRequest, xpathOfJsonNode, newValue);
		return updatedJsonRequest;
	}

	public static String postProcessJson(String strJsonResponse, String xpathOfJsonNode) {

		String valueToBeStored = getNodeValue(strJsonResponse, xpathOfJsonNode);
		return valueToBeStored;
	}

	public static boolean compareEqualsJson(String strJsonResponse, String xpathOfJsonNode, String valueToBeCompared) {

		boolean testResult = false;
		testResult = compareEqualsJsonNodeValue(strJsonResponse, xpathOfJsonNode, valueToBeCompared);
		return testResult;
	}
	
	public static String deleteNodeInRequestJson(String strJsonRequest, String xpathOfJsonNode) {
		return deleteJsonNode(strJsonRequest, xpathOfJsonNode);
	}
	
	public static String addPrecedingNodeInRequestJson(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		return addPrecedingSiblingJsonNode(strJsonRequest, xpathOfJsonNode, nodeName);
	}
	
	public static String addFollowingNodeInRequestJson(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		return addFollowingSiblingJsonNode(strJsonRequest, xpathOfJsonNode, nodeName);
	}
	
	public static String addChildNodeInRequestJson(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		return addChildJsonNode(strJsonRequest, xpathOfJsonNode, nodeName);
	}

	public static boolean verifyPresenceOfNodeInJsonRequest(String strJsonRequest, String xpathOfJsonNode) {
		return checkPresenceOfJsonNode(strJsonRequest, xpathOfJsonNode);
	}
	
	public static boolean verifyPresenceOfNodeInJsonResponse(String strJsonResponse, String xpathOfJsonNode) {
		return checkPresenceOfJsonNode(strJsonResponse, xpathOfJsonNode);
	}
}
