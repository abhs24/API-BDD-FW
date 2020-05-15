package com.api.framework.message.processor;

import java.util.Map;

public class SoapMessageProcessor implements IMessageProcessor {

	@Override
	public String applyPreProcessOnTestRequest(String strRequest, Map<String, String> testResponseValueMap,
			String preProcessNode, String preProcessValue) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Map<String, String> applyPostProcessOnTestResponse(String strRequest,
			Map<String, String> testResponseValueMap, String postProcessNode, String postProcessValue) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testResponseValueMap,
			String assertionNode, String assertionValue) {
		// TODO Auto-generated method stub
		return false;
	}

}
