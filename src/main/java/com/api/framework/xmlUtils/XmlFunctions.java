package com.api.framework.xmlUtils;

import org.dom4j.Document;

public class XmlFunctions extends XmlHandler {

	public static void preProcessXml(Document doc, String xpathOfNode, String newValue) {

		updateNodeValue(doc, xpathOfNode, newValue);
	}

	public static String postProcessXml(Document doc, String xpathOfNode) {

		String valueToBeStored = getNodeValue(doc, xpathOfNode);
		return valueToBeStored;

	}

	public static boolean compareEqualsXml(Document doc, String xpathOfNode, String valueToBeCompared) {

		boolean flag = false;
		flag = compareEqualsNodeValue(doc, xpathOfNode, valueToBeCompared);
		return flag;

	}

	public static boolean verifyEqualsXml(Document doc, String xpathOfNode, String valueToBeCompared) {

		boolean flag = false;
		flag = verifyNodeExist(doc, xpathOfNode, Boolean.valueOf(valueToBeCompared));
		return flag;

	}
}
