package com.api.framework.javaUtils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.common.PropertyHolder;
import com.api.framework.reporting.ExtentLogger;
import com.api.framework.reporting.ExtentReportTestFactory;
import com.api.framework.xmlUtils.XmlHandler;
import com.mifmif.common.regex.Generex;

public class UtilityFunctions {

	private static DateTimeFormatter dtf;
	private static LocalDateTime now;
	private static String defaultDateFormt = "yyyy-MM-dd";

	private static final Logger logger = LoggerFactory.getLogger(UtilityFunctions.class);

	public static String getCurrentDateWithTime() {

		dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
		now = LocalDateTime.now();
		return dtf.format(now);

	}

	public static String generateUniqueValue(String preProcessValue) {

		String randomPreProcessValue = null;
		randomPreProcessValue = preProcessValue.replaceAll("RANDOM_NUMBER", "").replaceAll("<<<", "").replaceAll(">>>",
				"");
		String[] tempArray = randomPreProcessValue.split("_");

		String preProcessPart1 = tempArray[0];
		String preProcessPart2 = generateUniqueNumberOfDigit(tempArray[1]);

		randomPreProcessValue = preProcessPart1 + preProcessPart2;
		return randomPreProcessValue;
	}

	// Newly Created
	public static String getSystemDateValue(String preProcessValue) {

		String strDate = null;
		preProcessValue = preProcessValue.replaceAll("<<<", "").replaceAll(">>>", "");
		if (preProcessValue.contains("SYSDATE")) {

			Date date = new Date();

			String[] splitArr = null;
			splitArr = preProcessValue.split("_");

			if (splitArr[0].contains("+")) {

				String[] splitArrDate = splitArr[0].split("\\+");

				String number = findByRegEx("\\d+", splitArrDate[1], null);
				String format = findByRegEx("[a-zA-Z]+", splitArrDate[1], null);
				format = format == null ? "d" : format;
				date = addValueToDate(date, Integer.parseInt(number), format);

			} else if (splitArr[0].contains("-")) {
				String[] splitArrDate = splitArr[0].split("\\-");
				String number = findByRegEx("\\d+", splitArrDate[1], null);
				String format = findByRegEx("[a-zA-Z]+", splitArrDate[1], null);
				format = format == null ? "d" : format;
				date = addValueToDate(date, Integer.parseInt("-" + number), format);

			} else {

				date = getCurrentDate(date);
			}

			SimpleDateFormat formatter = null;
			if (preProcessValue.contains("_")) {
				formatter = new SimpleDateFormat(splitArr[1]);
			} else {
				formatter = new SimpleDateFormat(defaultDateFormt);
			}

			strDate = formatter.format(date);

		}

		return strDate;

	}

	public static Date addDays(Date date, int days) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE, days);

		return cal.getTime();
	}

	public static Date substractDays(Date date, int days) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE, -days);

		return cal.getTime();
	}

	public static Date getCurrentDate(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		return cal.getTime();
	}

	public static long convertToMiliseconds(String seconds) {
		return Integer.parseInt(seconds) * 1000;
	}

	public static String generateUniqueNumberOfDigit(String lengthOfRandomNumber) {

		String randomNumber = "";
		randomNumber = ("" + System.currentTimeMillis() + "" + System.currentTimeMillis());
		randomNumber = randomNumber.substring(randomNumber.length() - Integer.parseInt(lengthOfRandomNumber),
				randomNumber.length());
		return randomNumber;
	}

	public static String convertStringArrayToString(String[] stringArray) {

		StringBuilder builder = new StringBuilder();
		for (String s : stringArray) {
			builder.append(s);
		}
		String convertedString = builder.toString();
		return convertedString;
	}

	public static void waitForSeconds(int seconds) {
		try {
			Thread.sleep(seconds * 1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public static String readStringFromFile(String fileName) {

		BufferedReader reader;
		String outputString = null;
		try {
			reader = new BufferedReader(new FileReader(fileName));
			StringBuilder stringBuilder = new StringBuilder();
			String line = null;
			String ls = System.getProperty("line.separator");
			while ((line = reader.readLine()) != null) {
				stringBuilder.append(line);
				stringBuilder.append(ls);
			}
			stringBuilder.deleteCharAt(stringBuilder.length() - 1);
			reader.close();

			outputString = stringBuilder.toString();
		} catch (IOException e) {
			logger.error("*********ERROR : Exception occurred while fetching request template at path '" + fileName
					+ "'. Please check if the template is present or template name contains file extension");
			ExtentLogger.error("*********ERROR : Exception occurred while fetching request template at path '" + fileName
					+ "'. Please check if the template is present or template name contains file extension");
			e.printStackTrace();
		}
		return outputString;

	}

	public static String getTemplateRequestFromReqPath(String templateName, String requestFormat, String messageName) {

		String templateRequest = null;

		if (templateName.contains(">")) {
			templateName = templateName.replaceAll(">", "/");

		}

		String requestPath = PropertyHolder.testSuiteConfigurationsProperties
				.getProperty("application.request.template.path") + "/" + requestFormat + "/" + templateName;

		if (requestFormat.equalsIgnoreCase("XML")) {
			requestPath = requestPath + ".xml";
			templateRequest = XmlHandler.parseXmlFile(requestPath);
		} else {
			if (requestFormat.equalsIgnoreCase("JSON")) {
				requestPath = requestPath + ".json";
				templateRequest = UtilityFunctions.readStringFromFile(requestPath);
			} else {
				if (requestFormat.equalsIgnoreCase("SOAP")) {
					requestPath = requestPath + ".xml";
					templateRequest = UtilityFunctions.readStringFromFile(requestPath);
				}
			}
		}
		return templateRequest;

	}

	public static List<String> findAllByRegEx(String regExp, String sourceString) {
		Integer count = 0;
		String[] ResultArray = null;
		String pattern = regExp;
		Pattern r = Pattern.compile(pattern);
		Matcher m = r.matcher(sourceString);

		while (m.find()) {
			count++;
		}
		ResultArray = new String[count];
		count = 0;
		m.reset();
		while (m.find()) {
			count++;
			ResultArray[count - 1] = m.group();
		}
		return Arrays.asList(ResultArray);
	}

	public static String generateUUIDValue() {
		return UUID.randomUUID().toString();
	}

	public static String findByRegEx(String regExp, String sourceString, Integer index_opt) {
		Integer count = 0;
		if (index_opt == null) {
			index_opt = 1;
		}

		String pattern = regExp;
		Pattern r = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
		Matcher m = r.matcher(sourceString);
		while (m.find()) {
			count++;
			if (count == index_opt) {
				return m.group();
			}
		}
		return null;
	}

	public static Date addValueToDate(Date date, int value, String format) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);

		if (format.equalsIgnoreCase("y")) {
			cal.add(Calendar.YEAR, value);
		} else if (format.equalsIgnoreCase("M")) {
			cal.add(Calendar.MONTH, value);
		} else if (format.equalsIgnoreCase("d")) {
			cal.add(Calendar.DATE, value);
		} else if (format.equalsIgnoreCase("min")) {
			cal.add(Calendar.MINUTE, value);
		} else if (format.equalsIgnoreCase("H")) {
			cal.add(Calendar.HOUR, value);
		} else if (format.equalsIgnoreCase("S")) {
			cal.add(Calendar.SECOND, value);
		}

		return cal.getTime();
	}

	/**
	 * This method will fetch cucumber tags to be executed from testNG.xml file and
	 * run-config.properties files and return logical combination of them
	 * @param tagsToExecuteFromTestNG - Tags mentioned in testng.xml file
	 * @return tagsToBeExecuted as String - Logical combination of tags in testng.xml and run-config.properties
	 */
	public static String fetchTagsToBeExecuted(String tagsToExecuteFromTestNG) {

		String tagsToBeExecuted = "";
		try {
			if (!PropertyHolder.testSuiteConfigurationsProperties.getProperty("additional.tags.to.execute").isEmpty()
					|| !PropertyHolder.testSuiteConfigurationsProperties.getProperty("additional.tags.to.execute")
							.equalsIgnoreCase("")) {
				if (tagsToExecuteFromTestNG.trim() != "" && tagsToExecuteFromTestNG != null) {
					tagsToBeExecuted = tagsToExecuteFromTestNG + " or "
							+ PropertyHolder.testSuiteConfigurationsProperties
									.getProperty("additional.tags.to.execute");
					System.out.println("********* Tags fetched from Property File :: "
							+ PropertyHolder.testSuiteConfigurationsProperties
									.getProperty("additional.tags.to.execute"));
					System.out.println("********* Tags fetched from TestNG.xml File :: " + tagsToExecuteFromTestNG);
				} else {
					tagsToBeExecuted = PropertyHolder.testSuiteConfigurationsProperties
							.getProperty("additional.tags.to.execute");
					System.out.println("********* Tags fetched only from Property File :: "
							+ PropertyHolder.testSuiteConfigurationsProperties
									.getProperty("additional.tags.to.execute"));
				}
			} else {
				if (tagsToExecuteFromTestNG.trim() != "" && tagsToExecuteFromTestNG != null) {
					tagsToBeExecuted = tagsToExecuteFromTestNG;
					logger.info("********* Tags fetched only from TestNG.xml File :: " + tagsToExecuteFromTestNG);
				} else {
					tagsToBeExecuted = " ";
					logger.info(
							"********* Tags Not Provided in testNG.xml or RunConfiguration.properties file, ignoring tags and executing all scenarios in the path");
				}
			}
		} catch (Exception e) {
			logger.error("Exception*************");
			e.printStackTrace();
		}
		return tagsToBeExecuted;
	}

	/**
	 * This method will return the value of the property passed as propertyName
	 * @param propertyName as String
	 * @return propertyValue as String
	 */
	public static String getPropertyValue(String propertyName) {
		String propertyValue = null;
		String actualPropertyName = propertyName;
		try {
			// Check the step generated property at test case level
			if (TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap().containsKey(actualPropertyName))
				propertyValue = TestContext.getTestExecutionDataHolder().getTestCaseLevelPropertyMap()
						.get(actualPropertyName);
			// Check the step generated property at test suite level
			else if (TestContext.getTestExecutionDataHolder().getTestSuiteLevelPropertyMap()
					.containsKey(actualPropertyName))
				propertyValue = TestContext.getTestExecutionDataHolder().getTestSuiteLevelPropertyMap()
						.get(actualPropertyName);
			// Check property generated from System or from property file
			else if (PropertyHolder.testSuiteConfigurationsProperties.containsKey(actualPropertyName))
				propertyValue = PropertyHolder.testSuiteConfigurationsProperties.getProperty(actualPropertyName);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return propertyValue;
	}

	/**
	 * This method will generate and return a random String that match the pattern
	 * used in this Generex. For details, refer:
	 * http://javadox.com/com.github.mifmif/generex/0.0.3/com/mifmif/common/regex/Generex.html
	 * 
	 * @param parameter as String
	 * @return generex - Randomly generated regex
	 */
	public static String generateRandomStringFromRegex(String parameter) {
		String expression = parameter.replaceAll("REGEX_", "").replaceAll("<<<", "").replaceAll(">>>", "");
		Generex generex = new Generex(expression);
		// Generate random String
		return generex.random();
	}
	
	public static String epochToTime(Long epoch) {
		Date date = new Date(epoch);
		DateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'+05:30'");
		return format.format(date);

	}
	
	public static int stringToInt(String strValue) {
		int intValue = 0;
		try {
			intValue = Integer.parseInt(strValue);
		} catch (NumberFormatException e) {
			logger.error("****** ERROR !!! " + strValue + " is incorrect. Please provide " + strValue
					+ "  in seconds and it should be integer.");
			ExtentLogger.error("****** ERROR !!! " + strValue + "  is incorrect. Please provide " + strValue
					+ "  in seconds and it should be integer.");
			e.printStackTrace();
		}
		return intValue;
	}
	
	private enum OSType {
        Windows, MacOS, Linux, Other
    };

    protected static OSType detectedOS;
	
	public static String getOSName() {
		if (detectedOS == null) {
			String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
			if ((OS.indexOf("mac") >= 0) || (OS.indexOf("darwin") >= 0)) {
				detectedOS = OSType.MacOS;
				logger.info("Detected OS Type: " + detectedOS);
			} else if (OS.indexOf("win") >= 0) {
				detectedOS = OSType.Windows;
				logger.info("Detected OS Type: " + detectedOS);
			} else if (OS.indexOf("nux") >= 0) {
				detectedOS = OSType.Linux;
				logger.info("Detected OS Type: " + detectedOS);
			} else {
				detectedOS = OSType.Other;
				logger.info("Detected OS Type: " + detectedOS);
			}
		}
		return detectedOS.toString();
	}
}
