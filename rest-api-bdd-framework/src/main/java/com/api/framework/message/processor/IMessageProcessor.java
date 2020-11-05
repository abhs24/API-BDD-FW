package com.api.framework.message.processor;

import java.util.Map;

public interface IMessageProcessor {

	// Pre-Process
	public String applyPreProcessModifyNodeValueInRequest(String strRequest, Map<String, String> testResponseValueMap,
			String preProcessNode, String preProcessValue);

	public String applyPreProcessDeleteNodeInRequest(String strRequest, String preProcessNodePath);
	
	public String applyPreProcessAddPrecedingNodeInRequest(String strRequest, String preProcessNodePath, String nodeName);
	
	public String applyPreProcessAddFollowingNodeInRequest(String strRequest, String preProcessNodePath, String nodeName);
	
	public String applyPreProcessAddChildNodeInRequest(String strRequest, String preProcessNodePath, String nodeName);
	
	// Post-Process
	public Map<String, String> applyPostProcessOnTestResponse(String strRequest,
			Map<String, String> testResponseValueMap, String postProcessNode, String postProcessValue);
	
	// Assertion
	public boolean applyAssertionsOnTestResponse(String strResponse, Map<String, String> testResponseValueMap,
			String assertionNode, String assertionValue);
}
