package com.api.framework.httpUtils;

public class RestHttpHandlerObjectFactory {
		
	private static ThreadLocal<RestHttpHandler> restHttpHandler=new ThreadLocal<RestHttpHandler>();
	
	public static void createInstance(){
		restHttpHandler.set(new RestHttpHandler());		
	}
	
	public static RestHttpHandler getHttpHandlerInstance() {
		return restHttpHandler.get();
	}
   
	public static void endInstance(){
		restHttpHandler.remove();	
	}
	
}
