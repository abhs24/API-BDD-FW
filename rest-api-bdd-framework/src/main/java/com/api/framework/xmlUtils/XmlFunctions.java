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
	
	public static void deleteNodeInRequestXml(Document doc, String xpathOfNode) {
		deleteNode(doc, xpathOfNode);
	}
	
	public static void addPrecedingNodeInRequestXml(Document doc, String xpathOfNode, String nodeName) {
		addNodeBeforeReferenceNode(doc, nodeName, xpathOfNode);
	}
	
	public static void addFollowingNodeInRequestXml(Document doc, String xpathOfNode, String nodeName) {
		addNodeAfterReferenceNode(doc, nodeName, xpathOfNode);
	}
	
	public static void addChildNodeInRequestXml(Document doc, String xpathOfNode, String nodeName) {
		addChildNode(doc, nodeName, xpathOfNode);
	}
	
	public static void addMultipleChildNodeInRequestXml(Document doc, String xpathOfNode, String nodeName) {
		addChildxml(doc, nodeName, xpathOfNode);
	}
	
	public static boolean verifyPresenceOfNodeInXMLRequest(Document doc, String xpathOfNode) {
		return checkPresenceOfXmlNode(doc, xpathOfNode);
	}
	
	public static boolean verifyPresenceOfNodeInXMLResponse(Document doc, String xpathOfNode) {
		return checkPresenceOfXmlNode(doc, xpathOfNode);
	}
}
