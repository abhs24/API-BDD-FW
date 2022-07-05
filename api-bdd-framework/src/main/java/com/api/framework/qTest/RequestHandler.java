package com.api.framework.qTest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.api.framework.jsonUtils.JsonHandler;
import com.api.framework.reporting.ExtentLogger;

public class RequestHandler {

	/**
	 * This method will execute GET Rest Http Method
	 * @param uri - Service endpoint URI
	 * @param headerMap - headerMap
	 * @return httpGetResponse as String
	 */
	public String sendGetRestApiToServer(String uri, Map<String, String> headerMap) {

		CloseableHttpClient httpClient;
		httpClient = HttpClients.createDefault();
		HttpGet httpGetRequest = new HttpGet(uri);
		String httpGetResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		if (headerMap.isEmpty()) {
			httpGetRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpGetRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		try {
			closeableHttpResponse = httpClient.execute(httpGetRequest);
			httpGetResponse = getStringFromInputStream(
					new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			ExtentLogger.error(e);
		}
		return httpGetResponse;
	}

	/**
	 * This method will execute POST REST Http Method and return the http response
	 * @param postData - Request template to be sent to server
	 * @param uri - Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @return httpPostResponse as String
	 */
	public String sendPostRestApiToServer(String postData, String uri, Map<String, String> headerMap) {
		CloseableHttpClient httpClient;
		httpClient = HttpClients.createDefault();
		HttpPost httpPostRequest = new HttpPost(uri);
		CloseableHttpResponse closeableHttpResponse;
		int statusCode = 0;
		if (headerMap.isEmpty()) {
			httpPostRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpPostRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		String httpPostResponse = "";
		StringEntity entity;

		try {
			entity = new StringEntity(postData, StandardCharsets.UTF_8);
			httpPostRequest.setEntity(entity);
			closeableHttpResponse = httpClient.execute(httpPostRequest);
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			httpPostResponse = getStringFromInputStream(
					new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			ExtentLogger.error(e1);
		}

		if (statusCode == 200 || statusCode == 201)
			return httpPostResponse;
		else
			return "Post request failed with error : " + httpPostResponse;
	}

	/**
	 * This method will extract String response into String from InputStreamReader
	 * @param is InputStreamReader
	 * @return sb StringBuilder as String
	 */
	private String getStringFromInputStream(InputStreamReader is) {
		BufferedReader br = null;
		StringBuilder sb = new StringBuilder();

		String str;
		try {

			br = new BufferedReader(is);
			while ((str = br.readLine()) != null) {
				sb.append(str);
			}

		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (br != null) {
				try {
					br.close();
				} catch (IOException e) {
					ExtentLogger.error(e);
				}
			}
		}
		return sb.toString();
	}

	public List<String> getAllNodeValue(String strJsonResponse, String xpathOfJsonNode) {

		List<String> nodeList = null;
		JsonPath jsonPath = null;

		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			nodeList = readAllJsonNodeValueFromJsonPath(jsonPath, strJsonResponse);

		} catch (Exception e) {
			ExtentLogger.error(e);
		}
		return nodeList;
	}

	@SuppressWarnings("null")
	private static List<String> readAllJsonNodeValueFromJsonPath(JsonPath jsonPath, String strJsonResponse) {

		List<Object> jsonObjectlist = null;
		List<String> nodeList = new ArrayList<>();

		if (null != jsonPath && jsonPath.isDefinite()) {
			nodeList.add(jsonPath.read(strJsonResponse));
		} else {
			jsonObjectlist = jsonPath.read(strJsonResponse);
		}

		for (Object object : jsonObjectlist) {

			nodeList.add(object.toString());
		}

		return nodeList;

	}
	
	public String getNodeValueForQTest(String strJsonResponse, String xpathOfJsonNode) {

		String nodeValue = "";
		JsonPath jsonPath = null;

		try {
			jsonPath = JsonPath.compile(xpathOfJsonNode);
			nodeValue = JsonHandler.readJsonNodeValueFromJsonPath(jsonPath, strJsonResponse);
		} catch (Exception e) {
			ExtentLogger.error(e);
		}
		return nodeValue;
	}
	
	public String updateJsonNodeValueInQTest(String strJsonRequest, String xpathOfJsonNode, String valueToBeUpdated) {

		DocumentContext jsonDocumentContext = null;
		String jsonKey = "";
		String jsonPath = "";
		try {
			jsonKey = xpathOfJsonNode.substring(xpathOfJsonNode.lastIndexOf(".") + 1);
			jsonPath = xpathOfJsonNode.substring(0, xpathOfJsonNode.lastIndexOf("."));
			jsonDocumentContext = JsonPath.parse(strJsonRequest);
			Object parsedValue = null;
			if (valueToBeUpdated == null || valueToBeUpdated.equals("") || valueToBeUpdated.equalsIgnoreCase("null")) {
				parsedValue = valueToBeUpdated;
			} else {
				parsedValue = JsonPath.read(valueToBeUpdated, "$");
			}
			jsonDocumentContext.put(jsonPath, jsonKey, parsedValue);
		} catch (Exception e) {
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return jsonDocumentContext.jsonString();
	}
	
}
