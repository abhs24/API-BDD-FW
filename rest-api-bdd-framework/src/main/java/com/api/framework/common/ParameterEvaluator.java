package com.api.framework.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.javaUtils.TestContext;
import com.api.framework.javaUtils.UtilityFunctions;
import com.api.framework.reporting.ExtentReportTestFactory;

public class ParameterEvaluator {

	private static final Logger logger = LoggerFactory.getLogger(ParameterEvaluator.class);
	private static Map<String, String> keyWordsSwitchCasesMap = new HashMap<>();

	static {

		keyWordsSwitchCasesMap.put("<<<RANDOM_NUMBER", "Generate RANDOM Value");
		keyWordsSwitchCasesMap.put("<<<SYSDATE", "Use Sysdate");
		keyWordsSwitchCasesMap.put("<<<REGEX", "Use Regex");
		keyWordsSwitchCasesMap.put("<<<UUID_STRING", "Generate UUID Value");
		keyWordsSwitchCasesMap.put("HASH_KEY_", "Use Hash Key");
	}

	/**
	 * This method will evaluate the parameter as per given keyword
	 * 
	 * @param parameter
	 * @return
	 */
	public static synchronized String evaluateParameter(String parameter) {
		return getEvaluatedParameter(getOperationToBePerformed(parameter), parameter);
	}

	public static String getOperationToBePerformed(String parameter) {

//      TO-DO : Convert this loop into Jaba 8 using Lambda and/or Stream()	
		
//		if (keyWordsSwitchCasesMap.entrySet().stream().filter(entry -> parameter.contains(entry.getKey())).findFirst()
//				.toString().equalsIgnoreCase("Optional.empty"))
//			return "default";
//		else
//			return keyWordsSwitchCasesMap.entrySet().stream().filter(entry -> parameter.contains(entry.getKey()))
//					.findFirst().toString();
		
		//String operation = "default";		
		//for (String keyword : keyWordsSwitchCasesMap.keySet()) {
			//if (parameter.contains(keyword)) {
				//operation = keyWordsSwitchCasesMap.get(keyword);
				//break;
			//}
		//}
		
		String operation = keyWordsSwitchCasesMap.entrySet().stream().filter(e -> {
			if (parameter != null && !parameter.equals("")) {
				return parameter.contains(e.getKey());
			} else {
				return false;
			}
		}).map(Map.Entry::getValue).findFirst().orElse("default");
		
		return operation;
	}

	public static String getEvaluatedParameter(String operation, String parameter) {
		String processedParameter = "";
		try {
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
				if (null != UtilityFunctions.getPropertyValue(parameter))
					processedParameter = UtilityFunctions.getPropertyValue(parameter);
				else
					processedParameter = parameter;
				break;
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("There is some problem in Evaluating Parameter. Please check logs for more details");
			ExtentReportTestFactory.getTest()
					.error("There is some problem in Evaluating Parameter. Please check logs for more details");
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
	public static synchronized void setTestSuiteLevelProperty(String parameter, String propertyName) {
		try {
			String processedparameter = evaluateParameter(parameter);
			TestContext.getTestExecutionDataHolder().getTestSuiteLevelPropertyMap().put(propertyName,
					processedparameter);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(
					"****** ERROR !!! There is some problem in setting test suite level property. Please check logs for more details");
		}
	}

	/**
	 * This method will evaluate the parameter as per given keyword and set the
	 * outcome value in the given property at test case level
	 * 
	 * @param parameter
	 * @param propertyName
	 */
	public static synchronized void setTestCaseLevelProperty(String parameter, String propertyName) {
		try {
			String processedparameter = evaluateParameter(parameter);
			TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap().put(propertyName,
					processedparameter);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(
					"****** ERROR !!! There is some problem in setting test case level property. Please check logs for more details");
		}
	}

	/**
	 * This method will evaluate the end point URI for parameters
	 * 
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
