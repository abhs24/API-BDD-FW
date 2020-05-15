package com.api.framework.message.processor;

import java.util.Map;

public interface IMessageProcessor {

	public String applyPreProcessOnTestRequest(String strRequest, Map<String, String> testResponseValueMap,
			String preProcessNode, String preProcessValue);

	public Map<String, String> applyPostProcessOnTestResponse(String strRequest,
			Map<String, String> testResponseValueMap, String postProcessNode, String postProcessValue);

	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testResponseValueMap,
			String assertionNode, String assertionValue);

	//public void set(IMessageProcessor messageProcessor);

}
