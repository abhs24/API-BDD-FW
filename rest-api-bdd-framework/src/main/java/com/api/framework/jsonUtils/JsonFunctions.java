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

}
