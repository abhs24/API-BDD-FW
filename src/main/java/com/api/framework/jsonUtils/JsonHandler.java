package com.api.framework.jsonUtils;

import com.api.framework.reporting.ExtentLogger;

public class JsonHandler {

	private static String updatedJsonRequestAfterPreProcess = null;
	private static String jsonNodeValueToBeStored = null;
	private static boolean compareEqualsResultFlag = false;

	public static String updateJsonNodeValue(String strJsonRequest, String xpathOfJsonNode, String valueToBeUpdated) {
		String nodeName = "";
		int repeatIndex, startindex, endindex = 0;
		try {
			nodeName = getJsonNodeName(xpathOfJsonNode);
			repeatIndex = getPreProcessJsonNodeRepeatIndex(xpathOfJsonNode);
			startindex = getJsonNodeStartIndex(strJsonRequest, nodeName, repeatIndex);
			if (startindex != -1) {
				endindex = startindex + nodeName.length();
				updatedJsonRequestAfterPreProcess = getUpdatedJsonRequestAfterPreProcess(strJsonRequest, nodeName,
						endindex, valueToBeUpdated);

				ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] has been updated to \""
						+ valueToBeUpdated + "\"");
			} else {
				ExtentLogger.info("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the request !!!");

			}

		} catch (Exception e) {
			ExtentLogger
					.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode + "] !!!");
			 ExtentLogger.error(e);
		}

		return updatedJsonRequestAfterPreProcess;
	}

	public static String getNodeValue(String strJsonResponse, String xpathOfJsonNode) {

		String jsonNodeName = null;
		int postStartindex = 0, postEndindex = 0;
		try {
			jsonNodeName = getJsonNodeName(xpathOfJsonNode);
			int repeatIndex2 = getPreProcessJsonNodeRepeatIndex(xpathOfJsonNode);
			if (postStartindex != -1) {
				postStartindex = getJsonNodeStartIndex(strJsonResponse, jsonNodeName, repeatIndex2);
				postEndindex = postStartindex + jsonNodeName.length();
				jsonNodeValueToBeStored = getJsonNodeValue(strJsonResponse, jsonNodeName, postEndindex);
				ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] is \""
						+ jsonNodeValueToBeStored + "\"");
			} else {
				ExtentLogger.error("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the response !!!");

			}
		} catch (Exception e) {
			ExtentLogger
					.info("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);

		}

		return jsonNodeValueToBeStored;
	}

	public static Boolean compareEqualsJsonNodeValue(String strJsonResponse, String xpathOfJsonNode,
			String valueToBeCompared) {

		String assertionNodeName = "";
		int repeatIndex3, assertStartindex = 0, assertEndindex = 0;
		try {

			assertionNodeName = getJsonNodeName(xpathOfJsonNode);
			repeatIndex3 = getPreProcessJsonNodeRepeatIndex(xpathOfJsonNode);
			if (assertStartindex != -1) {
				assertStartindex = getJsonNodeStartIndex(strJsonResponse, assertionNodeName, repeatIndex3);
				assertEndindex = assertStartindex + assertionNodeName.length();
				compareEqualsResultFlag = compareEqualsNodeValue(strJsonResponse, assertionNodeName, valueToBeCompared,
						assertEndindex);

			} else {
				ExtentLogger.error("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the response !!!");
			}
		} catch (Exception e) {
			ExtentLogger
					.error("*********ERROR : Exception Occurred while comparing value of [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);
		}
		return compareEqualsResultFlag;
	}

	private static String getJsonNodeName(String nodeXpath) {

		String[] nodeArray = nodeXpath.replace("//", "/").split("/");
		String nodeName = nodeArray[nodeArray.length - 1];
		String updatedNodeName = "";
		if (nodeName.contains("[")) {
			int beginIndex = nodeName.indexOf('[');
			updatedNodeName = nodeName.substring(0, beginIndex);
		} else
			updatedNodeName = nodeName;

		return updatedNodeName;
	}

	private static String getJsonNodeValue(String inputJsonResponse, String postProcessNodeName, int endIndex) {

		String jsonNodeValue = "";
		if (inputJsonResponse.contains(postProcessNodeName)) {
			String jsonPart = inputJsonResponse.substring(endIndex + 3);
			int indexOfEndOfValue = jsonPart.indexOf("\",");
			jsonNodeValue = jsonPart.substring(0, indexOfEndOfValue);
		}
		return jsonNodeValue;
	}

	private static boolean compareEqualsNodeValue(String inputJsonResponse, String postProcessNodeName,
			String valueToBeCompared, int endIndex) {

		boolean flag;
		String jsonNodeValue = "";
		String jsonPart = inputJsonResponse.substring(endIndex + 3);
		int indexOfEndOfValue = jsonPart.indexOf("\",");
		jsonNodeValue = jsonPart.substring(0, indexOfEndOfValue);

		if (jsonNodeValue.contentEquals(valueToBeCompared)) {
			flag = true;
			ExtentLogger.info("*********INFO : Value of Node [" + postProcessNodeName + "] as \"" + valueToBeCompared
					+ "\" has been verified successfully.");
		} else {
			flag = false;
			ExtentLogger.info("*********ERROR : CompareEquals is unsuccessful for node [" + postProcessNodeName + "]"
					+ "Actual Value : " + jsonNodeValue + " Expected Value : " + valueToBeCompared);
		}

		return flag;
	}

	private static int getPreProcessJsonNodeRepeatIndex(String preProcessNode) {

		int repeatIndex;
		if (preProcessNode.contains("[")) {
			int beginIndex = preProcessNode.indexOf('[');
			int endIndex = preProcessNode.indexOf(']');
			String index = preProcessNode.substring(beginIndex + 1, endIndex);
			repeatIndex = Integer.parseInt(index);
		} else {
			repeatIndex = 0;
		}

		return repeatIndex;
	}

	private static String getUpdatedJsonRequestAfterPreProcess(String inputJsonRequest, String preProcessNodeName,
			int endIndex, String preProcessValueToBeUpdated) {

		String updatedJson = "";
		String jsonPart1 = inputJsonRequest.substring(0, endIndex + 3);
		String jsonPart2 = inputJsonRequest.substring(endIndex + 3);
		int indexOfEndOfValue = jsonPart2.indexOf("\"");
		String jsonRemainingString = jsonPart2.substring(indexOfEndOfValue);
		String jsonPart3 = preProcessValueToBeUpdated + jsonRemainingString;
		updatedJson = jsonPart1 + jsonPart3;
		return updatedJson;
	}

	public static int getJsonNodeStartIndex(String inputJson, String nodeName, int repeatIndex) {
		String searchableString = inputJson;
		String keyword = nodeName;
		int startindex = 0;
		int index = searchableString.indexOf(keyword);

		for (int i = 0; i <= repeatIndex; i++) {
			startindex = index;
			index = searchableString.indexOf(keyword, index + keyword.length());
		}
		return startindex;

	}

}
