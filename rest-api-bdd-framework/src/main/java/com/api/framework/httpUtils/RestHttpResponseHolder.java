package com.api.framework.httpUtils;

import org.apache.http.client.methods.CloseableHttpResponse;

public class RestHttpResponseHolder {
	
	private int statusCode;
	private CloseableHttpResponse closeableHttpResponse;
	
	private static ThreadLocal<RestHttpResponseHolder> responseHolder = new ThreadLocal<RestHttpResponseHolder>();
	
	static {
		responseHolder.set(new RestHttpResponseHolder());
	}
	
	public static int getStatusCode() {
	    return responseHolder.get().statusCode;
	}
	public static void setStatusCode(int inputStatusCode) {	
		responseHolder.set(new RestHttpResponseHolder());
	    responseHolder.get().statusCode = inputStatusCode;
	} 
	
	public static CloseableHttpResponse getCloseableHttpResponse() {
		return responseHolder.get().closeableHttpResponse;
	}
	
	public static void setCloseableHttpResponse(CloseableHttpResponse httpResponse) {
		 responseHolder.get().closeableHttpResponse = httpResponse;
	}

}


