package com.api.framework.xmlUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.StringReader;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.testng.Assert;
import org.xml.sax.InputSource;
import com.api.framework.reporting.ExtentLogger;

public class XmlHandler {

	private static Element rootElement;
	private static Document objXmlDocument;
	private static Document objXmlReqDocument;
	private static Document objXmlResDocument;

	public static Document getXmlDocumentObject() {
		return objXmlDocument;
	}

	public static Document getXmlReqDocumentObject() {
		return objXmlReqDocument;
	}

	public static Document getXmlResDocumentObject() {
		return objXmlResDocument;
	}

	public static Element getXmlDocRootElement(Document doc) {
		rootElement = doc.getRootElement();
		return rootElement;
	}

	/**
	 * @param filename
	 * @return
	 */
	public static String parseXmlFile(String templatePath) {

		try {
			File inputFile = new File(templatePath);
			SAXReader reader = new SAXReader();
			objXmlDocument = reader.read(inputFile);
			templatePath = objXmlDocument.asXML();
		} catch (Exception e) {
			e.printStackTrace();

			ExtentLogger.error("*********ERROR : Exception occurred while fetching request template !!!");
			ExtentLogger.error(e);
		}
		return templatePath;
	}

	public static synchronized Document parseXmlRequestInStringFormat(String xmlReqMessage) {

		try {
			SAXReader reader = new SAXReader();
			objXmlReqDocument = reader.read(new InputSource(new StringReader(xmlReqMessage)));

		} catch (Exception e) {
			ExtentLogger.error("*********ERROR : Exception occurred while reading the XML request !!!");
			ExtentLogger.error(e);
			Assert.fail("Error in reading XML Request!!!");
		}
		return objXmlReqDocument;
	}

	public static String getXmlRequest(String templatePath) throws Exception {
		BufferedReader bufferedreader = null;
		String templateRequest = "", string;
		try {
			File file = new File(templatePath);

			bufferedreader = new BufferedReader(new FileReader(file));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		while ((string = bufferedreader.readLine()) != null) {
			templateRequest += string;
		}
		return templateRequest;
	}

	public static Document parseXmlResponseInStringFormat(String xmlResMessage) {

		try {
			SAXReader reader = new SAXReader();
			objXmlResDocument = reader.read(new InputSource(new StringReader(xmlResMessage)));
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception occurred while receiving response from server !!!");
			Assert.fail("Error in reading XML Response!!!");
		}

		return objXmlResDocument;
	}

	public static void formatXmlDocument(Document doc) {

		OutputFormat format = OutputFormat.createPrettyPrint();
		XMLWriter writer;
		try {
			writer = new XMLWriter(System.out, format);
			writer.write(doc);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public static String getNodeValue(Document doc, String xpathOfNode) {
		String nodeValue = "";
		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			if (node != null) {
				nodeValue = node.getText();
				ExtentLogger.info("*********INFO : Value of Node [" + xpathOfNode + "] is \"" + nodeValue + "\"");
			} else
				ExtentLogger.info("*********INFO : Node [" + xpathOfNode + "] is not present in the response !!!");

		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while fetching value of [" + xpathOfNode + "] !!!");
			ExtentLogger.error(e);
		}
		return nodeValue;
	}

	/**
	 * @param doc
	 * @param xpathOfNode
	 * @param newValue
	 */
	public static void updateNodeValue(Document doc, String xpathOfNode, String newValue) {

		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			node.setText(newValue);
			ExtentLogger.info(
					"*********INFO : Value of Node [" + xpathOfNode + "] has been updated to \"" + newValue + "\"");
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while updating value of [" + xpathOfNode + "] !!!");
			ExtentLogger.error(e);
		}
	}

	public static String getAttributeValueOfNode(Document doc, String xpathOfNode, String attributeName) {

		Node node = doc.selectSingleNode(xpathOfNode);
		String attributeValue = node.valueOf(attributeName);
		return attributeValue;
	}

	public static void deleteNode(Document doc, String xpathOfNode) {

		Node nodeToBeDeleted = doc.selectSingleNode(xpathOfNode);
		nodeToBeDeleted.detach();

	}

	public static Boolean compareEqualsNodeValue(Document doc, String xpathOfNode, String valueToBeCompared) {

		Boolean result = null;
		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			if (node != null) {
				String actualVaule = node.getText();
				if (actualVaule.equalsIgnoreCase(valueToBeCompared)) {
					result = true;
					ExtentLogger.info("*********INFO : Value of Node [" + xpathOfNode + "] as \"" + valueToBeCompared
							+ "\" has been verified successfully.");
				} else {
					result = false;
					ExtentLogger.info("*********INFO : CompareEquals is unsuccessful for node [" + xpathOfNode + "]"
							+ "Actual Value : " + actualVaule + " Expected Value : " + valueToBeCompared);
				}
			} else {
				ExtentLogger.info("*********ERROR : Node [" + xpathOfNode + "] is not present ");
				result = false;
			}
		} catch (Exception e) {
			ExtentLogger.error(e);
		}

		return result;
	}

	public static Boolean verifyNodeExist(Document doc, String xpathOfNode, boolean valueToBeCompared) {

		Boolean result = false;
		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			if (node != null) {
				result = true;
			} else {
				ExtentLogger.info("*********ERROR : Node [" + xpathOfNode + "] is not present ");
				result = false;
			}
		} catch (Exception e) {
			ExtentLogger.error(e);
		}

		return result;
	}
}
