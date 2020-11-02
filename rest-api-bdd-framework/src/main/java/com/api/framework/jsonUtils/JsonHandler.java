package com.api.framework.jsonUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.reporting.ExtentLogger;
import com.fasterxml.jackson.core.JsonPointer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

public class JsonHandler {

	private static final Logger logger = LoggerFactory.getLogger(JsonHandler.class);

	public static String updateJsonNodeValue(String strJsonRequest, String xpathOfJsonNode, String valueToBeUpdated) {

		DocumentContext jsonDocumentContext = null;
		String jsonKey = "";
		String jsonPath = "";
		try {
			jsonKey = xpathOfJsonNode.substring(xpathOfJsonNode.lastIndexOf(".") + 1);
			jsonPath = xpathOfJsonNode.substring(0, xpathOfJsonNode.lastIndexOf("."));
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			Object parsedValue = JsonPath.read(valueToBeUpdated, "$");
			jsonDocumentContext.put(jsonPath, jsonKey, parsedValue);
			logger.info(jsonDocumentContext.jsonString().toString());
			logger.info(
					"*********INFO : Value of Node [" + jsonKey + "] has been updated to \"" + valueToBeUpdated + "\"");
			ExtentLogger.info(
					"*********INFO : Value of Node [" + jsonKey + "] has been updated to \"" + valueToBeUpdated + "\"");
		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception Occurred while updating value of [" + jsonKey + "] !!!");
			ExtentLogger.error(e);
			logger.error("*********ERROR : Exception Occurred while updating value of [" + jsonKey + "] !!!" + "\n");
			e.printStackTrace();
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
				logger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] is \"" + nodeValue + "\"");
			} else {
				ExtentLogger.info("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the response !!!");
				logger.info("*********INFO : Node [" + xpathOfJsonNode + "] is not present in the response !!!");
			}
		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			ExtentLogger.error(e);
			logger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			e.printStackTrace();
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
				if (actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[0].trim())
						|| actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[1].trim())) {
					result = true;
					ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \""
							+ valueToBeCompared + "\" has been verified successfully.");
					logger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \""
							+ valueToBeCompared + "\" has been verified successfully.");
				} else {
					result = false;
					ExtentLogger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode
							+ "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
					logger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode
							+ "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
				}
			} else {
				if (actualValue.equalsIgnoreCase(valueToBeCompared)) {
					result = true;
					ExtentLogger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \""
							+ valueToBeCompared + "\" has been verified successfully.");
					logger.info("*********INFO : Value of Node [" + xpathOfJsonNode + "] as \""
							+ valueToBeCompared + "\" has been verified successfully.");
				} else {
					result = false;
					ExtentLogger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode
							+ "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
					logger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfJsonNode
							+ "]" + "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
				}
			}

		} catch (Exception e) {
			result = false;
			ExtentLogger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			ExtentLogger.error(e);
			logger.error("*********ERROR : Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "] !!! Please check if JsonPath is correct.");
			e.printStackTrace();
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

	/**
	 * This method will delete the given node
	 * 
	 * @param strJsonRequest
	 * @param xpathOfJsonNode
	 * @return
	 */
	public static String deleteJsonNode(String strJsonRequest, String xpathOfJsonNode) {
		DocumentContext jsonDocumentContext = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			jsonDocumentContext.delete(xpathOfJsonNode);
			ExtentLogger.info("*********INFO : Node [" + xpathOfJsonNode + "] has been deleted");
			logger.info("*********INFO : Node [" + xpathOfJsonNode + "] has been deleted");
		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception Occurred while deleting node [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);
			logger.error("*********ERROR : Exception Occurred while deleting node [" + xpathOfJsonNode + "] !!!");
			e.printStackTrace();
		}

		return jsonDocumentContext.jsonString();
	}

	/**
	 * This method will add child node to given reference node. This should be used
	 * only if there is at-least one child node present
	 * 
	 * @param strJsonRequest
	 * @param xpathOfJsonNode
	 * @param nodeName
	 * @return
	 */
	public static String addChildJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			jsonDocumentContext.put(xpathOfJsonNode, nodeName, "");
			ExtentLogger.info("*********INFO : Node [" + nodeName + "] has been added to " + xpathOfJsonNode);
			logger.info("*********INFO : Node [" + nodeName + "] has been added to " + xpathOfJsonNode);
		} catch (Exception e) {
			ExtentLogger
					.error("*********ERROR : Exception Occurred while adding node to [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);
			logger
			.error("*********ERROR : Exception Occurred while adding node to [" + xpathOfJsonNode + "] !!!");
			e.printStackTrace();
		}

		return jsonDocumentContext.jsonString();
	}

	/**
	 * This method will add preceding sibling to the reference node
	 * 
	 * @param strJsonRequest
	 * @param xpathOfJsonNode
	 * @param nodeName
	 * @return
	 */
	public static String addPrecedingSiblingJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;

		JsonNode jsonNode = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			String nameOfNode = "\"" + nodeName + "\" :\"dummy\"";

			// Reformatting the json path as per Jackson libraries requirement
			String xpathOfRefJsonNode = xpathOfJsonNode.replace(".", "/").replace("$", "");

			ObjectMapper objectMapper = new ObjectMapper();
			jsonNode = objectMapper.readTree(jsonDocumentContext.jsonString().toString());
			//logger.info("Before adding node "+jsonNode.toPrettyString());

			JsonPointer valueNodePointer = JsonPointer.compile(xpathOfRefJsonNode);
			JsonPointer containerPointer = valueNodePointer.head();
			JsonNode parentJsonNode = jsonNode.at(containerPointer);
			String fieldName = valueNodePointer.last().toString().replace("/", "");
			String parentfieldName = containerPointer.last().toString().replace("/", "");

			// String manipulation to create node before reference node
			String[] jsonData = parentJsonNode.toPrettyString().split("\"" + fieldName + "\"");
			String newNode = jsonData[0] + nameOfNode + "," + "\"" + fieldName + "\"" + jsonData[1] + ",";
			JsonNode actualObj = objectMapper.readTree(newNode);

			// Remove the parent node so that we can replace it with newly created parent
			// node
			((ObjectNode) parentJsonNode).removeAll();
			JsonPointer valueNodePointer1 = JsonPointer.compile(containerPointer.toString());
			JsonPointer containerPointer1 = valueNodePointer1.head();
			JsonNode parentJsonNode1 = jsonNode.at(containerPointer1);
			((ObjectNode) parentJsonNode1).replace(parentfieldName, actualObj);
			// Print the json
			// System.out.println("After adding node "+jsonNode.toPrettyString());
			ExtentLogger.info("*********INFO : Node [" + nodeName + "] has been added before " + xpathOfJsonNode);
			logger.info("*********INFO : Node [" + nodeName + "] has been added before " + xpathOfJsonNode);
		} catch (Exception e) {
			ExtentLogger.error(
					"*********ERROR : Exception Occurred while adding node before [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);
			logger.error(
					"*********ERROR : Exception Occurred while adding node before [" + xpathOfJsonNode + "] !!!");
			e.printStackTrace();
		}

		return jsonNode.toPrettyString();
	}

	/**
	 * This method will add following sibling to the reference node
	 * 
	 * @param strJsonRequest
	 * @param xpathOfJsonNode
	 * @param nodeName
	 * @return
	 */
	public static String addFollowingSiblingJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;
		String outputJson = null;

		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			// Using Jackson Library
			String xpathOfRefJsonNode = xpathOfJsonNode.replace(".", "/").replace("$", "");

			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode jsonNode = objectMapper.readTree(jsonDocumentContext.jsonString().toString());
			//logger.info("Before adding node " + jsonNode.toPrettyString());

			JsonPointer valueNodePointer = JsonPointer.compile(xpathOfRefJsonNode);
			JsonPointer containerNodePointer = valueNodePointer.head();
			String parentFieldName = containerNodePointer.last().toString().replace("/", "");
			String fieldName = valueNodePointer.last().toString().replace("/", "");
			JsonNode parentNodeValue = jsonNode.at(containerNodePointer);

			// Get all the keys in parent node and add them to Array
			JsonNode parentNodeToBeModified = objectMapper.readTree(parentNodeValue.toPrettyString());
			Iterator<String> keys = parentNodeToBeModified.fieldNames();
			ArrayList<String> siblingsArrayList = new ArrayList<String>();
			while (keys.hasNext()) {
				String key = keys.next();
				siblingsArrayList.add(key);
			}

			// If the node to be updated is last node in parent, add the node directly
			if (siblingsArrayList.get(siblingsArrayList.size() - 1).equalsIgnoreCase(fieldName)) {
				// Putting dummy value to the node created
				((ObjectNode) parentNodeToBeModified).put(nodeName, "dummy");

				// Remove the parent node and replace it with updated parent node reference
				((ObjectNode) parentNodeValue).removeAll();
				JsonPointer valueNodePointer1 = JsonPointer.compile(containerNodePointer.toString());
				JsonPointer containerPointer1 = valueNodePointer1.head();
				JsonNode parentJsonNode1 = jsonNode.at(containerPointer1);
				((ObjectNode) parentJsonNode1).replace(parentFieldName, parentNodeToBeModified);
				outputJson = jsonNode.toPrettyString();
			}
			// If the node to be updated is not last node, add preceding sibling to the next
			// node
			else {
				String xpathOfNextNode = containerNodePointer.toString() + "/"
						+ siblingsArrayList.get(siblingsArrayList.indexOf(fieldName) + 1);
				outputJson = addPrecedingSiblingJsonNode(strJsonRequest, xpathOfNextNode, nodeName);
			}

			ExtentLogger.info("*********INFO : Node [" + nodeName + "] has been added after " + xpathOfJsonNode);
			logger.info("*********INFO : Node [" + nodeName + "] has been added after " + xpathOfJsonNode);
		} catch (Exception e) {
			ExtentLogger
					.error("*********ERROR : Exception Occurred while adding node after [" + xpathOfJsonNode + "] !!!");
			ExtentLogger.error(e);
			logger
			.error("*********ERROR : Exception Occurred while adding node after [" + xpathOfJsonNode + "] !!!");
			e.printStackTrace();
		}

		return outputJson;
	}

}
