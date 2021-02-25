package com.api.framework.common;

import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomJavaProperties extends Properties {
	/**
	* @deprecated Do not use this method. Alternatively you can use method getProperty()
	*/
	@Override  @Deprecated
	public synchronized Object get(Object key) {
		return super.get(key);
	}

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LoggerFactory.getLogger(CustomJavaProperties.class);

	@Override
	public String getProperty(String key) {
		if (null!=System.getProperty(key)) {
			logger.info("Property '"+key+ "' has been fetched at runtime from System properties");
			return System.getProperty(key);
		}
		if(null!=super.getProperty(key))
		{
			logger.debug("Property '"+key+ "' has been fetched at runtime from application properties");
			return super.getProperty(key);
		}else
			logger.error("There is some problem in fetching property '"+key+ "' !!!! Please ensure property '"+key+"' is defined ");
			return null;
	}

}
