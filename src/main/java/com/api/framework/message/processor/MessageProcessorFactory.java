package com.api.framework.message.processor;

public class MessageProcessorFactory {

	private static ThreadLocal<IMessageProcessor> messageProcessorTypeInstance = new ThreadLocal<IMessageProcessor>();

	private static MessageProcessor messageProcessor;

	public static void createInstance() {
		messageProcessor = new MessageProcessor();
	}

	public static MessageProcessor getMessageProcessor() {
		return messageProcessor;
	}

	public static IMessageProcessor getIMessageProcessorTypeInstance() {
		return messageProcessorTypeInstance.get();
	}

	public static void setIMessageProcessorTypeInstance(IMessageProcessor messageProcessor) {
		messageProcessorTypeInstance.set(messageProcessor);
	}

	public static void endIMessageProcessorInstance() {
		messageProcessorTypeInstance.remove();
	}

}
