package com.api.framework.jsonUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.validator.routines.RegexValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.common.PropertyHolder;
import com.api.framework.reporting.ExtentLogger;
import com.fasterxml.jackson.core.JsonPointer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.ReadContext;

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
			
			Object parsedValue = (valueToBeUpdated == null || valueToBeUpdated.equals("")
					|| valueToBeUpdated.equalsIgnoreCase("null"))
							? valueToBeUpdated : valueToBeUpdated.matches("^0+\\d+") || valueToBeUpdated.contains(" ") 
							? valueToBeUpdated : JsonPath.read(valueToBeUpdated, "$");
			
			jsonDocumentContext.put(jsonPath, jsonKey, parsedValue);
			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				logger.info(jsonDocumentContext.jsonString().toString());
			loggerPrinter(true, "Value of Node [" + jsonKey + "] has been updated to \"" + valueToBeUpdated + "\"");
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while updating value of [" + jsonKey + "]");
			ExtentLogger.error(e);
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
				loggerPrinter(true, "Value of Node [" + xpathOfJsonNode + "] is \"" + nodeValue + "\"");
			} else {
				loggerPrinter(true, "Node [" + xpathOfJsonNode + "] is not present in the response !!!");
			}
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "]. Please check if JsonPath is correct.");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
		return nodeValue;
	}

	public static Boolean compareEqualsJsonNodeValue(String strJsonResponse, String xpathOfJsonNode,
			String valueToBeCompared) {

		Boolean result = null;
		String actualValue = "";
		String message = null;

		JsonPath jsonPath = null;
		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			actualValue = readJsonNodeValueFromJsonPath(jsonPath, strJsonResponse);

			if (valueToBeCompared.contains("||")) {
				if (actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[0].trim())
						|| actualValue.equalsIgnoreCase(valueToBeCompared.split("\\|\\|")[1].trim())) {
					result = true;
					message = "Value of Node [" + xpathOfJsonNode + "] as \"" + valueToBeCompared
							+ "\" has been verified successfully.";
					loggerPrinter(result, message);
				} else {
					result = false;
					message = "!!! Comparison is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value : "
							+ actualValue + " Expected Value : " + valueToBeCompared;
					loggerPrinter(result, message);
				}
			} else if (valueToBeCompared.contains("<<<REGEX_")) {
				String actualRegex = valueToBeCompared.replaceAll("REGEX_", "").replaceAll("<<<", "").replaceAll(">>>",
						"");
				RegexValidator validator = new RegexValidator(actualRegex);
				if (null != validator.match(actualValue)) {
					result = true;
					message = "Value of Node [" + xpathOfJsonNode + "] as \"" + actualRegex
							+ "\" has been matched successfully.";
					loggerPrinter(result, message);

				} else {
					result = false;
					message = "!!! Comparison is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value : "
							+ actualValue + " Expected Match : " + actualRegex;
					loggerPrinter(result, message);

				}
			} else if (valueToBeCompared.contains("<<<CONTAINS_")) {
				// Implementation for checking substring in the response
				String actualValueToBeCompared = valueToBeCompared.replaceAll("CONTAINS_", "").replaceAll("<<<", "")
						.replaceAll(">>>", "");
				if (actualValue.contains(actualValueToBeCompared)) {
					result = true;
					message = "Value of Node [" + xpathOfJsonNode + "] contains \"" + actualValueToBeCompared
							+ "\" has been verified successfully.";
					loggerPrinter(result, message);
				} else {
					result = false;
					message = "!!! Comparison is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value '"
							+ actualValue + "' does not contain expected value " + actualValueToBeCompared;
					loggerPrinter(result, message);
				}
			} else {
				if (actualValue.equalsIgnoreCase(valueToBeCompared)) {
					result = true;
					message = "Value of Node [" + xpathOfJsonNode + "] as \"" + valueToBeCompared
							+ "\" has been verified successfully.";
					loggerPrinter(result, message);

				} else {
					result = false;
					message = "!!! Comparison is unsuccessful for node [" + xpathOfJsonNode + "]" + "Actual Value : "
							+ actualValue + " Expected Value : " + valueToBeCompared;
					loggerPrinter(result, message);
				}
			}

		} catch (Exception e) {
			result = false;
			ExtentLogger.error(e);
			message = "!!! Exception Occurred while fetching value of [" + xpathOfJsonNode
					+ "]. Please check if JsonPath is correct.";
			loggerPrinter(result, message);
			e.printStackTrace();
		}

		return result;
	}

	public static String readJsonNodeValueFromJsonPath(JsonPath jsonPath, String strJsonResponse) {

		List<Object> jsonObjectlist = null;
		Object jsonNodeValue = "";

		if (null != jsonPath && jsonPath.isDefinite()) {
			jsonNodeValue = jsonPath.read(strJsonResponse);
		} else {
			jsonObjectlist = jsonPath.read(strJsonResponse);
			jsonNodeValue = jsonObjectlist.get(0);
		}
		if (jsonNodeValue == null) {
			return "null";
		} else
			return jsonNodeValue.toString();

	}

	/**
	 * This method will delete the given node
	 * 
	 * @param strJsonRequest - JsonRequest as String
	 * @param xpathOfJsonNode - x-path of jsonNode to be deleted
	 * @return jsonDocumentContext after deleting the node (as String)
	 */
	public static String deleteJsonNode(String strJsonRequest, String xpathOfJsonNode) {
		DocumentContext jsonDocumentContext = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			jsonDocumentContext.delete(xpathOfJsonNode);
			loggerPrinter(true, "Node [" + xpathOfJsonNode + "] has been deleted");
		} catch (Exception e) {
			ExtentLogger.error(e);
			loggerPrinter(false, "!!! Exception Occurred while deleting node [" + xpathOfJsonNode + "]");
			e.printStackTrace();
		}

		return jsonDocumentContext.jsonString();
	}

	/**
	 * This method will add child node to given reference node. This should be used only if there is at-least one child
	 * node present
	 * 
	 * @param strJsonRequest - Request Payload as String
	 * @param xpathOfJsonNode - Path of the json node
	 * @param nodeName - Name of the node to be added
	 * @return updatedJson - Json after addition of Child node
	 */
	public static String addChildJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			jsonDocumentContext.put(xpathOfJsonNode, nodeName, "");
			loggerPrinter(true, "Node [" + nodeName + "] has been added to " + xpathOfJsonNode);
			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				logger.info(jsonDocumentContext.jsonString().toString());
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while adding node to [" + xpathOfJsonNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return jsonDocumentContext.jsonString();
	}

	/**
	 * This method will add preceding sibling to the reference node
	 * 
	 * @param strJsonRequest - Request Payload as String
	 * @param xpathOfJsonNode - Path of the json node
	 * @param nodeName - Name of the node to be added
	 * @return updatedJson - Json after addition of Sibling node
	 */
	public static String addPrecedingSiblingJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;

		JsonNode jsonNode = null;
		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			// Reformatting the json path as per Jackson libraries requirement
			String xpathOfRefJsonNode = xpathOfJsonNode.replace(".", "/").replace("$", "");
			ObjectMapper objectMapper = new ObjectMapper();
			jsonNode = objectMapper.readTree(jsonDocumentContext.jsonString().toString());
			// logger.info("Before adding node "+jsonNode.toPrettyString());

			String nameOfNode = "\"" + nodeName + "\" :\"dummy\"";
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
			jsonNode = removeAndReplaceWithNewNode(jsonNode, parentJsonNode, containerPointer, parentfieldName,
					actualObj);

			loggerPrinter(true, "Node [" + nodeName + "] has been added before " + xpathOfJsonNode);
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while adding node before [" + xpathOfJsonNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return jsonNode.toPrettyString();
	}

	/**
	 * This method will add following sibling to the reference node
	 * 
	 * @param strJsonRequest - Request Payload as String
	 * @param xpathOfJsonNode - Path of the json node
	 * @param nodeName - Name of the node to be added
	 * @return updatedJson - Json after addition of Sibling node
	 */
	public static String addFollowingSiblingJsonNode(String strJsonRequest, String xpathOfJsonNode, String nodeName) {
		DocumentContext jsonDocumentContext = null;
		String outputJson = null;

		try {
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			// Using Jackson Library
			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode jsonNode = objectMapper.readTree(jsonDocumentContext.jsonString().toString());
			// logger.info("Before adding node " + jsonNode.toPrettyString());

			String xpathOfRefJsonNode = xpathOfJsonNode.replace(".", "/").replace("$", "");

			JsonPointer valueNodePointer = JsonPointer.compile(xpathOfRefJsonNode);
			JsonPointer containerNodePointer = valueNodePointer.head();
			String parentFieldName = containerNodePointer.last().toString().replace("/", "");
			String fieldName = valueNodePointer.last().toString().replace("/", "");
			JsonNode parentNodeValue = jsonNode.at(containerNodePointer);

			JsonNode parentNodeToBeModified = objectMapper.readTree(parentNodeValue.toPrettyString());
			ArrayList<String> siblingsArrayList = getAllKeysOfNodeAsArrayList(parentNodeToBeModified);
			// If the node to be updated is last node in parent, add the node directly
			if (siblingsArrayList.get(siblingsArrayList.size() - 1).equalsIgnoreCase(fieldName)) {
				((ObjectNode) parentNodeToBeModified).put(nodeName, "dummy");
				outputJson = removeAndReplaceWithNewNode(jsonNode, parentNodeValue, containerNodePointer,
						parentFieldName, parentNodeToBeModified).toPrettyString();
			}
			// If the node to be updated is not last node, add preceding sibling to the next
			// node
			else {
				String xpathOfNextNode = containerNodePointer.toString() + "/"
						+ siblingsArrayList.get(siblingsArrayList.indexOf(fieldName) + 1);
				outputJson = addPrecedingSiblingJsonNode(strJsonRequest, xpathOfNextNode, nodeName);
			}
			loggerPrinter(true, "Node [" + nodeName + "] has been added after " + xpathOfJsonNode);
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while adding node after [" + xpathOfJsonNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return outputJson;
	}

	/**
	 * This method will return all the keys inside a node as array list
	 * 
	 * @param node JsonNode
	 * @return arrayList as String
	 */
	public static ArrayList<String> getAllKeysOfNodeAsArrayList(JsonNode node) {
		Iterator<String> keys = node.fieldNames();
		ArrayList<String> arrayList = new ArrayList<String>();
		while (keys.hasNext()) {
			String key = keys.next();
			arrayList.add(key);
		}

		return arrayList;
	}

	/**
	 * This method will remove the given node and replace it with new node provided
	 * 
	 * @param rootJsonNode JsonNode of root
	 * @param parentJsonNode JsonNode of parent
	 * @param parentNodePointer Pointer JsonNode of parent
	 * @param nodeName - Name of Json Node to be removed
	 * @param newNode - New Json Node
	 * @return rootJsonNode as JsonNode
	 */
	public static JsonNode removeAndReplaceWithNewNode(JsonNode rootJsonNode, JsonNode parentJsonNode,
			JsonPointer parentNodePointer, String nodeName, JsonNode newNode) {
		((ObjectNode) parentJsonNode).removeAll();
		JsonPointer valueNodePointer = JsonPointer.compile(parentNodePointer.toString());
		JsonPointer containerPointer = valueNodePointer.head();
		JsonNode parentNode = rootJsonNode.at(containerPointer);
		((ObjectNode) parentNode).replace(nodeName, newNode);
		return rootJsonNode;
	}

	/**
	 * This method will print the logger based on the result
	 * 
	 * @param result as Boolean
	 * @param message as String
	 */
	private static void loggerPrinter(Boolean result, String message) {

		if (result == true) {
			ExtentLogger.info(message);
			logger.info(message);
		} else {
			ExtentLogger.error(message);
			logger.error(message);
		}
	}

	/**
	 * This method will return true if the xpath is present in the jsonString else false
	 * 
	 * @param jsonString - Json document in String format
	 * @param jsonPath - Json Path in String format
	 * @return flag as boolean value
	 */
	public static boolean checkPresenceOfJsonNode(String jsonString, String jsonPath) {
		Boolean flag = false;
		try {
			if (jsonString == null) {
				flag = false;
				loggerPrinter(false, "!!! Json String can not ne null. Please ensure to enter valid jsonString");
			}
			if (!jsonPath.startsWith("$")) {
				jsonPath = "$." + jsonPath;
			}
			ReadContext jsonDocContext = JsonPath.parse(jsonString);
			Object value = jsonDocContext.read(jsonPath);

			if (value == null) {
				flag = false;
				loggerPrinter(false, "!!! Json path '" + jsonPath + "' doesn't exist in the given json string");
			} else {
				flag = true;
				loggerPrinter(true, "Json path '" + jsonPath + "' found in the given json string");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	public static int getJsonNodeCountFromJsonPath(String xpathOfJsonNode, String strJson) {

		JsonPath jsonPath = null;
		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			List<Object> jsonObjectlist = null;
			jsonObjectlist = jsonPath.read(strJson);
			return jsonObjectlist.size();
		} catch (Exception e) {
			logger.error("Failed to get test step count!!!");
			e.printStackTrace();
		}
		return 0;

	}
	
	/**
	 * Method to store inputJson (jsonResponse in most cases) to the map containing unique keys with prefix
	 * @param inputJson - json response
	 * @param map - Empty testCaseResponseMap
	 * @return map - testCaseResponseMap with response content 
	 * @throws JsonMappingException JsonMappingException
	 * @throws JsonProcessingException JsonProcessingException
	 */
	public static Map<String, String> storeJsonInMap(String inputJson, Map<String, String> map) throws JsonMappingException, JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		JsonNode node = mapper.readTree(inputJson);
		return processJson("", node, map);
	}
	
	private static Map<String, String> processJson(String prefix, JsonNode currentNode, Map<String, String> map) {
		if (currentNode.isArray()) {
			ArrayNode arrayNode = (ArrayNode) currentNode;
			Iterator<JsonNode> node = arrayNode.elements();
			int index = 1;
			while (node.hasNext()) {
				processJson(!prefix.isEmpty() ? prefix + "-" + index : String.valueOf(index), node.next(), map);
				index += 1;
			}
		} else if (currentNode.isObject()) {
			currentNode.fields().forEachRemaining(entry -> processJson(
					!prefix.isEmpty() ? prefix + "-" + entry.getKey() : entry.getKey(), entry.getValue(), map));
		} else {
			map.put(prefix, currentNode.asText());
		}

		return map;
	}	
	
}
