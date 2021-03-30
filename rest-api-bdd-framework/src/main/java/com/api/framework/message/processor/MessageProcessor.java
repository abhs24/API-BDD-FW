package com.api.framework.message.processor;

import com.api.framework.reporting.ExtentLogger;

public class MessageProcessor {

	public IMessageProcessor getMessageProcessorInstance(String messageType) {

		IMessageProcessor objMessageProcessor = null;

		switch (messageType) {

		case "XML":
			objMessageProcessor = new XmlMessageProcessor();
			ExtentLogger.info("XMLMessageProcessor object of IMessageProcessor type has been created");
			break;

		case "JSON":
			objMessageProcessor = new JsonMessageProcessor();
			ExtentLogger.info("JsonMessageProcessor object of IMessageProcessor type has been created");
			break;

		case "SOAP":
			objMessageProcessor=new SoapMessageProcessor();
			ExtentLogger.info("SoapMessageProcessor object of IMessageProcessor type has been created");
			break;
		}
		return objMessageProcessor;
	}
}
