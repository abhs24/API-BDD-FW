package com.api.framework.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PropertyHolder {

	public static CustomJavaProperties testSuiteConfigurationsProperties = null;
	private static final Logger logger = LoggerFactory.getLogger(PropertyHolder.class);

	public static void loadPropertyFile(String propertyFilePath) {
		InputStream input;
		try {
			input = new FileInputStream(propertyFilePath);
			testSuiteConfigurationsProperties.load(input);

		} catch (FileNotFoundException e) {
			System.out.println("!!!!! " + propertyFilePath + " file Not found. \n Please create " + propertyFilePath
					+ " as src/test/resources/properties/user-defined location and provide configuration properly.");
			logger.error("!!!!! " + propertyFilePath + " file Not found. \n Please create " + propertyFilePath
					+ " as src/test/resources/properties/user-defined  location and provide configuration properly.");
			e.printStackTrace();
			System.exit(-1);
		} catch (IOException e) {
			System.out.println("Error while loading property " + propertyFilePath
					+ " file. \n Please check content of property file and try again.");
			logger.error("Error while loading property " + propertyFilePath
					+ " file. \n Please check content of property file and try again.");
			e.printStackTrace();
			System.exit(-1);
		}
	}

	public static void loadTestSuiteConfigProperties() {
		InputStream input;
		try {
			input = new FileInputStream("src/test/resources/properties/framework/test-suite-config.properties");
			testSuiteConfigurationsProperties = new CustomJavaProperties();
			testSuiteConfigurationsProperties.load(input);
			if(new File("src/test/resources/properties/framework/run-config.properties").exists())
				loadPropertyFile("src/test/resources/properties/framework/run-config.properties");
			if(new File("src/test/resources/extent.properties").exists())
				loadPropertyFile("src/test/resources/extent.properties");
	

			Set<Object> keyObjArray = testSuiteConfigurationsProperties.keySet().stream().collect(Collectors.toSet());
			for (Object keyObj : keyObjArray) {
				String currentPropertyKey = keyObj.toString();
				String additionalPropertyPaths = "";
				if (currentPropertyKey.equalsIgnoreCase("additional.property.files.path")) {

					additionalPropertyPaths = testSuiteConfigurationsProperties.getProperty(currentPropertyKey).toString();

					if (!additionalPropertyPaths.equalsIgnoreCase("")) {
						String[] additionalPropertyPathsArray = additionalPropertyPaths.split(";");
						for (String additionalPropertyPath : additionalPropertyPathsArray) {

							if (additionalPropertyPath.contains("/") && additionalPropertyPath.contains(".properties"))
								loadPropertyFile(additionalPropertyPath.trim());
							else
								loadPropertyFile(
										"src/test/resources/properties/user-defined/" + additionalPropertyPath.trim());
						}
					} else {
						System.out.println(
								"!!!!! additional.property.files.path value is EMPTY. \n Please provide at least one additional property path.");
						logger.error(
								"!!!!! additional.property.files.path value is EMPTY. \n Please provide at least one additional property path.");
					}
				}
			}

		} catch (FileNotFoundException e) {
			System.out.println(
					"!!!!! test-suite-config.properties file Not found. \n Please create test-suite-config.properties as src/test/resources/properties/framework location and provide configuration properly.");
			logger.error(
					"!!!!! test-suite-config.properties file Not found. \n Please create test-suite-config.properties as src/test/resources/properties/framework location and provide configuration properly.");
			e.printStackTrace();
			System.exit(-1);
		} catch (IOException e) {
			System.out.println(
					"Error while loading property test-suite-config.properties file. \n Please check content of property file and try again.");
			logger.error(
					"Error while loading property test-suite-config.properties file. \n Please check content of property file and try again.");
			e.printStackTrace();
			System.exit(-1);
		}
	}

	public static void loadEnvironmentConfigProperties(String environment) {
		InputStream input;
		File[] files = new File("src/test/resources/properties/user-defined").listFiles();
		for (File file : files) {
			if (file.getName().equalsIgnoreCase(environment + "-env-config.properties")) {
				try {
					input = new FileInputStream(file);
					CustomJavaProperties environmentConfig = new CustomJavaProperties();
					environmentConfig.load(input);
					testSuiteConfigurationsProperties.putAll(environmentConfig);
				} catch (FileNotFoundException e) {
					logger.error("!!!!! " + file.getAbsolutePath() + " file Not found. \n Please create " + environment
							+ "-env-config.properties at src/test/resources/properties/user-defined location and provide configuration properly.");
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
