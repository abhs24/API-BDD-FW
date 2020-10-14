package com.api.framework.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.listeners.ApiTestListener;

public class PropertyHolder {

	public static Properties testSuiteConfigurationsProperties = null;
	private static final Logger logger = LoggerFactory.getLogger(ApiTestListener.class);

	public static void loadPropertyFile(String propertyPath) {
		InputStream input;
		try {
			input = new FileInputStream(propertyPath);
			testSuiteConfigurationsProperties.load(input);

		} catch (FileNotFoundException e) {
			System.out.println("!!!!! " + propertyPath + " file Not found. \n Please create " + propertyPath
					+ " as src/test/resources location and provide configuration properly.");
			logger.error("!!!!! " + propertyPath + " file Not found. \n Please create " + propertyPath
					+ " as src/test/resources location and provide configuration properly.");
			e.printStackTrace();
			System.exit(-1);
		} catch (IOException e) {
			System.out.println("Error while loading property " + propertyPath
					+ " file. \n Please check content of property file and try again.");
			logger.error("Error while loading property " + propertyPath
					+ " file. \n Please check content of property file and try again.");
			e.printStackTrace();
			System.exit(-1);
		}
	}

	public static void loadTestSuiteConfigurationsProperties() {
		InputStream input;
		try {
			input = new FileInputStream("src/test/resources/properties/test-suite-configurations.properties");
			testSuiteConfigurationsProperties = new Properties();
			testSuiteConfigurationsProperties.load(input);

			for (Object propertyValueObj : testSuiteConfigurationsProperties.values()) {
				String propertyValue = propertyValueObj.toString();
				if (propertyValue.endsWith(".properties")) {
					loadPropertyFile(propertyValue);
				}
			}
		} catch (FileNotFoundException e) {
			System.out.println(
					"!!!!! test-suite-configurations.properties file Not found. \n Please create test-suite-configurations.properties as src/test/resources location and provide configuration properly.");
			logger.error(
					"!!!!! test-suite-configurations.properties file Not found. \n Please create test-suite-configurations.properties as src/test/resources location and provide configuration properly.");
			e.printStackTrace();
			System.exit(-1);
		} catch (IOException e) {
			System.out.println(
					"Error while loading property test-suite-configurations.properties file. \n Please check content of property file and try again.");
			logger.error(
					"Error while loading property test-suite-configurations.properties file. \n Please check content of property file and try again.");
			e.printStackTrace();
			System.exit(-1);
		}
	}

	public static void loadEnvironmentConfigProperties(String environment) {
		InputStream input;
		File[] files = new File("src/test/resources/properties").listFiles();
		for (File file : files) {
			if (file.isDirectory()) {
				logger.error(
						"!!!!! Unexpected structure found : src/test/resources/properties folder contain sub folders. It should contain only properties files. Load properties form sub folder is not yet implemented.");
			} else {
				if (file.getName().toUpperCase().startsWith(environment)) {
					try {
						input = new FileInputStream(file);
						Properties environmentConfig = new Properties();
						environmentConfig.load(input);
						testSuiteConfigurationsProperties.putAll(environmentConfig);
					} catch (FileNotFoundException e) {
						logger.error("!!!!! " + file.getAbsolutePath()
								+ " file Not found. \n Please create WebDriverConfig.properties as src/test/resources location and provide configuration properly.");
						logger.error("!!!!!  " + file.getAbsolutePath()
								+ " file Not found. \n Please create WebDriverConfig.properties as src/test/resources location and provide configuration properly.");
						e.printStackTrace();
						// System.exit(-1);
					} catch (IOException e) {
						logger.error("Error while loading property " + file.getAbsolutePath()
								+ " file. \n Please check content of property file and try again.");
						logger.error("Error while loading property " + file.getAbsolutePath()
								+ " file. \n Please check content of property file and try again.");
						e.printStackTrace();
						// System.exit(-1);
					}
				}
			}
		}
	}
}
