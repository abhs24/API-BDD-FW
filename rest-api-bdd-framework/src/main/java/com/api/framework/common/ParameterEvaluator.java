package com.api.framework.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;

public class ParameterEvaluator {

	private static final Logger logger = LoggerFactory.getLogger(ParameterEvaluator.class);

	public static String evaluateParameter(String parameter) {

		String operation = "default";
		String processedParameter = null;
		try {
			Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();
			keyWordsSwitchCasesMap.put("<<<RANDOM_NUMBER", "Generate RANDOM Value");
			keyWordsSwitchCasesMap.put("<<<SYSDATE", "Use Sysdate");
			keyWordsSwitchCasesMap.put("<<<REGEX", "Use Regex");
			keyWordsSwitchCasesMap.put("<<<UUID_STRING", "Generate UUID Value");
			keyWordsSwitchCasesMap.put("HASH_KEY_", "Use Hash Key");
			
			for (String keyword : keyWordsSwitchCasesMap.keySet()) {
				if (parameter.contains(keyword)) {
					operation = keyWordsSwitchCasesMap.get(keyword);
					break;
				}
			}

			switch (operation) {
			case "Generate RANDOM Value":
				processedParameter = UtilityFunctions.generateUniqueValue(parameter);
				break;

			case "Use Sysdate":
				processedParameter = UtilityFunctions.getSystemDateValue(parameter);
				break;

			case "Use Regex":
				processedParameter = UtilityFunctions.generateRandomStringFromRegex(parameter);
				break;

			case "Use Hash Key":
				if (parameter.startsWith("HASH_KEY"))
					processedParameter = TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap()
							.get(parameter);
				break;
				
			case "Generate UUID Value":
				processedParameter = UtilityFunctions.generateUUIDValue();
				break;

			case "default":
				if(null != UtilityFunctions.getPropertyValue(parameter))
					processedParameter = UtilityFunctions.getPropertyValue(parameter);
				else
				    processedParameter = parameter;
				break;
			}

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("There is some problem in Evaluating Parameter. Please check logs for more details");
		}
		return processedParameter;
	}

	/**
	 * This method will evaluate the parameter as per given keyword and set the
	 * outcome value in the given property at test suite level
	 * 
	 * @param parameter
	 * @param propertyName
	 */
	public static void setTestSuiteLevelProperty(String parameter, String propertyName) {
		try {
			String processedparameter = evaluateParameter(parameter);
			TestContext.getTestExecutionDataHolder().getTestSuiteLevelPropertyMap().put(propertyName, processedparameter);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("****** ERROR !!! There is some problem in setting test suite level property. Please check logs for more details");
		}
	}

	/**
	 * This method will evaluate the parameter as per given keyword and set the
	 * outcome value in the given property at test case level 
	 * 
	 * @param parameter
	 * @param propertyName
	 */
	public static void setTestCaseLevelProperty(String parameter, String propertyName) {
		try {
			String processedparameter = evaluateParameter(parameter);
			TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap().put(propertyName,
					processedparameter);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("****** ERROR !!! There is some problem in setting test case level property. Please check logs for more details");
		}
	}
	
	/**
	 * This method will evaluate the end point URI for parameters
	 * @param endPoint
	 * @return
	 */
	public static String evaluateEndpointUri(String endPoint) {
		if (null != endPoint && endPoint.contains("<<<")) {
			List<String> endPointParameters = UtilityFunctions.findAllByRegEx("<<<\\w+>>>", endPoint);
			for (String endPointParameter : endPointParameters) {
				String propertyName = endPointParameter.replaceAll(">>>", "").replaceAll("<<<", "");
				String strEndPointValue = ParameterEvaluator.evaluateParameter(propertyName);
				endPoint = endPoint.replaceAll(endPointParameter, strEndPointValue);
			}
		}
		return endPoint;
	}

}
