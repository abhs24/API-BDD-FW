package com.api.framework.common;

import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomJavaProperties extends Properties {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LoggerFactory.getLogger(CustomJavaProperties.class);

	@Override
	public String getProperty(String key) {
		if (null!=System.getProperty(key)) {
			logger.info("Property '"+key+ "' has been fetched at runtime from System properties");
			return System.getProperty(key);
		}
		logger.info("Property '"+key+ "' has been fetched at runtime from application properties");
		return super.getProperty(key);
	}

}
