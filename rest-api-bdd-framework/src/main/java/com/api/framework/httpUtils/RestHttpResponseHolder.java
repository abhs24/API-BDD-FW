package com.api.framework.httpUtils;

public class RestHttpResponseHolder {
	
	private static String responseCode;
	private static String responseMessage;
	private static String responseBody;
	private static int statusCode;
	
	public synchronized static int getStatusCode() {
		return statusCode;
	}
	public synchronized static void setStatusCode(int inputStatusCode) {
		statusCode = inputStatusCode;
	}	
	public static String getResponseCode() {
		return responseCode;
	}
	public static void setResponseCode(String inputResponseCode) {
		responseCode = inputResponseCode;
	}
	public static String getResponseMessage() {
		return responseMessage;
	}
	public static void setResponseMessage(String inputResponseMessage) {
		responseMessage = inputResponseMessage;
	}
	public static String getResponseBody() {
		return responseBody;
	}
	public static void setResponseBody(String inputResponseBody) {
		responseBody = inputResponseBody;
	}

}
