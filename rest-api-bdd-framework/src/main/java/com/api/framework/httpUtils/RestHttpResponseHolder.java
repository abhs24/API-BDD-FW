package com.api.framework.httpUtils;

public class RestHttpResponseHolder {
	
	/*private static String responseCode; 
	private static String responseMessage;
	private static String responseBody;*/

	private int statusCode;
	
	private static ThreadLocal<RestHttpResponseHolder> responseHolder = new ThreadLocal<RestHttpResponseHolder>();

	public static int getStatusCode() {
	    return responseHolder.get().statusCode;
	}
	public static void setStatusCode(int inputStatusCode) {
		responseHolder.set(new RestHttpResponseHolder());
	    responseHolder.get().statusCode = inputStatusCode;
	}    
	/*public synchronized static String getResponseCode() {
		return responseCode;
	}
	public synchronized static void setResponseCode(String inputResponseCode) {
		responseCode = inputResponseCode;
	}
	public synchronized static String getResponseMessage() {
		return responseMessage;
	}
	public synchronized static void setResponseMessage(String inputResponseMessage) {
		responseMessage = inputResponseMessage;
	}
	public synchronized static String getResponseBody() {
		return responseBody;
	}
	public synchronized static void setResponseBody(String inputResponseBody) {
		responseBody = inputResponseBody;
	}*/

}


