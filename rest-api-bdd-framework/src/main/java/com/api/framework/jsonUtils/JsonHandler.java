package com.api.framework.jsonUtils;

import java.util.ArrayList;
import java.util.List;
import com.api.framework.reporting.ExtentLogger;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

public class JsonHandler {

	public static String updateJsonNodeValue(String strJsonRequest, String xpathOfJsonNode, String valueToBeUpdated) {

		DocumentContext jsonDocumentContext = null;
		String jsonKey = "";
		String jsonPath = "";
		try {
			jsonKey = xpathOfJsonNode.substring(xpathOfJsonNode.lastIndexOf(".") + 1);
			jsonPath = xpathOfJsonNode.substring(0, xpathOfJsonNode.lastIndexOf("."));
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			jsonDocumentContext.put(jsonPath, jsonKey, valueToBeUpdated);
			ExtentLogger.info(
					"*********INFO : Value of Node [" + jsonKey + "] has been updated to \"" + valueToBeUpdated + "\"");
		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception Occurred while updating value of [" + jsonKey + "] !!!");
			ExtentLogger.error(e);
		}

		return jsonDocumentContext.jsonString();
	}

	public static String getNodeValue(String strJsonResponse, String xpathOfJsonNode) {

		String nodeValue = "";
		JsonPath jsonPath = null;

		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			nodeValue = readJsonNodeValueFromJsonPath(jsonPath, strJsonResponse);

			if (null != nodeValue) {
				ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] is \"" + nodeValue + "\"");
			} else
				ExtentLogger.info("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the response !!!");

		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			ExtentLogger.error(e);
		}
		return nodeValue;
	}

	public static Boolean compareEqualsJsonNodeValue(String strJsonResponse, String xpathOfJsonNode,
			String valueToBeCompared) {

		Boolean result = null;
		String actualValue = "";

		JsonPath jsonPath = null;
		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			actualValue = readJsonNodeValueFromJsonPath(jsonPath, strJsonResponse);

			if (valueToBeCompared.contains("||")) {
				if (actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[0].trim()) || actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[1].trim())) {
					result = true;
					ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \"" + valueToBeCompared + "\" has been verified successfully.");
				} else {
					result = false;
					ExtentLogger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
				}
			} else {
				if (actualValue.equalsIgnoreCase(valueToBeCompared)) {
					result = true;
					ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \"" + valueToBeCompared + "\" has been verified successfully.");
				} else {
					result = false;
					ExtentLogger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
				}
			}

		} catch (Exception e) {
			result = false;
			ExtentLogger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			ExtentLogger.error(e);
		}

		return result;
	}

	private static String readJsonNodeValueFromJsonPath(JsonPath jsonPath, String strJsonResponse) {

		List<Object> jsonObjectlist = null;
		Object jsonNodeValue = "";

		if (null != jsonPath && jsonPath.isDefinite()) {
			jsonNodeValue = jsonPath.read(strJsonResponse);
		} else {
			jsonObjectlist = jsonPath.read(strJsonResponse);
			jsonNodeValue = jsonObjectlist.get(0);
		}

		return jsonNodeValue.toString();

	}

}
