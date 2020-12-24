package com.api.framework.xmlUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.StringReader;
import java.util.List;

import org.apache.commons.validator.routines.RegexValidator;
import org.dom4j.Branch;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.dom4j.tree.DefaultElement;
import org.dom4j.tree.DefaultText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;

import com.api.framework.reporting.ExtentLogger;

public class XmlHandler {

	private static final Logger logger = LoggerFactory.getLogger(XmlHandler.class);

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
			logger.error("*********ERROR : Exception occurred while fetching request template !!!");
			e.printStackTrace();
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
			logger.error("*********ERROR : Exception occurred while reading the XML request !!!");
			e.printStackTrace();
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
			ExtentLogger.error("*********ERROR : Exception occurred while receiving response from server !!!");
			ExtentLogger.error(e);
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
				logger.info("*********INFO : Value of Node [" + xpathOfNode + "] is \"" + nodeValue + "\"");
			} else {
				ExtentLogger.info("*********INFO : Node [" + xpathOfNode + "] is not present in the response !!!");
				logger.info("*********INFO : Node [" + xpathOfNode + "] is not present in the response !!!");
			}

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
			logger.info("*********INFO : Value of Node [" + xpathOfNode + "] has been updated to \"" + newValue + "\"");
			formatXmlDocument(doc);
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while updating value of [" + xpathOfNode + "] !!!");
			logger.info("*********ERROR : Exception Occurred while updating value of [" + xpathOfNode + "] !!!");
			ExtentLogger.error(e);
		}
	}

	public static String getAttributeValueOfNode(Document doc, String xpathOfNode, String attributeName) {

		Node node = doc.selectSingleNode(xpathOfNode);
		String attributeValue = node.valueOf(attributeName);
		return attributeValue;
	}

	/**
	 * This method will delete the node
	 * 
	 * @param doc
	 * @param xpathOfNode
	 */
	public static void deleteNode(Document doc, String xpathOfNode) {
		try {
			Node nodeToBeDeleted = doc.selectSingleNode(xpathOfNode);
			nodeToBeDeleted.detach();
			ExtentLogger.info("*********INFO : Node Deleted : [" + xpathOfNode + "] ");
			logger.info("*********INFO : Node Deleted : [" + xpathOfNode + "] ");
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while deleting node [" + xpathOfNode + "] !!!");
			ExtentLogger.error(e);
			logger.info("*********ERROR : Exception Occurred while deleting node [" + xpathOfNode + "] !!!");
			e.printStackTrace();
		}
	}

	/**
	 * This method will add child node to given reference node. This should be used
	 * only if there is no child node
	 * 
	 * @param doc
	 * @param nodeName
	 * @param nodeValue
	 * @param xpathOfReferenceNode
	 */
	public static void addChildNode(Document doc, String nodeName, String xpathOfReferenceNode) {
		try {
			Node node = doc.selectSingleNode(xpathOfReferenceNode);
			((Branch) node).addElement(nodeName).addText("");
			ExtentLogger.info("*********INFO : Child Node '" + nodeName + "' Added to [" + xpathOfReferenceNode + "] ");
			logger.info("*********INFO : Child Node '" + nodeName + "' Added to [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while addding Child Node '" + nodeName + "' to ["
					+ xpathOfReferenceNode + "] !!!");
			ExtentLogger.error(e);
			logger.info("*********INFO : Child Node '" + nodeName + "' Added to [" + xpathOfReferenceNode + "] ");
			e.printStackTrace();
		}
	}

	/**
	 * This method will add preceding sibling node to the given reference node
	 * 
	 * @param doc
	 * @param nodeName
	 * @param nodeValue
	 * @param xpathOfReferenceNode
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void addNodeBeforeReferenceNode(Document doc, String nodeName, String xpathOfReferenceNode) {

		try {
			Node refNode = doc.selectSingleNode(xpathOfReferenceNode);
			Element parentElement = refNode.getParent();
			int index = parentElement.indexOf(refNode);
			DefaultElement newElement = new DefaultElement(nodeName);
			newElement.add(new DefaultText(""));
			if (index > 0) {
				List parentContent = doc.getRootElement().content();
				if (parentContent != null) {
					parentContent.add(index - 1, newElement);
				}
			}
			ExtentLogger.info(
					"*********INFO : Node '" + nodeName + "' added before the node [" + xpathOfReferenceNode + "] ");
			logger.info(
					"*********INFO : Node '" + nodeName + "' added before the node [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while adding node '" + nodeName
					+ "' to the parent node of [" + xpathOfReferenceNode + "] !!!");
			ExtentLogger.error(e);
			logger.info("*********ERROR : Exception Occurred while adding node '" + nodeName
					+ "' to the parent node of [" + xpathOfReferenceNode + "] !!!");
			e.printStackTrace();
		}
	}

	/**
	 * This method will add following sibling node to the given reference node
	 * 
	 * @param doc
	 * @param nodeName
	 * @param xpathOfReferenceNode
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void addNodeAfterReferenceNode(Document doc, String nodeName, String xpathOfReferenceNode) {

		try {
			Node refNode = doc.selectSingleNode(xpathOfReferenceNode);
			Element parentElement = refNode.getParent();
			int index = parentElement.indexOf(refNode);
			DefaultElement newElement = new DefaultElement(nodeName);
			newElement.add(new DefaultText(""));
			if (index > 0) {
				List parentContent = doc.getRootElement().content();
				if (parentContent != null) {
					parentContent.add(index + 1, newElement);
				}
			}
			ExtentLogger.info(
					"*********INFO : Node '" + nodeName + "' added after the node [" + xpathOfReferenceNode + "] ");
			logger.info("*********INFO : Node '" + nodeName + "' added after the node [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			ExtentLogger.info("*********ERROR : Exception Occurred while adding node '" + nodeName
					+ "' to the parent node of [" + xpathOfReferenceNode + "] !!!");
			ExtentLogger.error(e);
			logger.info("*********ERROR : Exception Occurred while adding node '" + nodeName
					+ "' to the parent node of [" + xpathOfReferenceNode + "] !!!");
			e.printStackTrace();
		}
	}

	public static Boolean compareEqualsNodeValue(Document doc, String xpathOfNode, String valueToBeCompared) {

		Boolean result = null;
		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			if (node != null) {
				String actualValue = node.getText();
				if (valueToBeCompared.contains("<<<REGEX_")) {
					String actualRegex = valueToBeCompared.replaceAll("REGEX_", "").replaceAll("<<<", "")
							.replaceAll(">>>", "");
					RegexValidator validator = new RegexValidator(actualRegex);
					if (null != validator.match(actualValue)) {
						result = true;
						ExtentLogger.info("*********INFO : Value of Node [" + xpathOfNode + "] as \"" + actualRegex
								+ "\" has been matched successfully.");
						logger.info("*********INFO : Value of Node [" + xpathOfNode + "] as \"" + actualRegex
								+ "\" has been matched successfully.");
					} else {
						result = false;
						ExtentLogger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfNode
								+ "]" + "Actual Value : " + actualValue + " Expected Match : " + actualRegex);
						logger.error("*********ERROR : CompareEquals is unsuccessful for node [" + xpathOfNode + "]"
								+ "Actual Value : " + actualValue + " Expected Match : " + actualRegex);
					}
				} else {
					if (actualValue.equalsIgnoreCase(valueToBeCompared)) {
						result = true;
						ExtentLogger.info("*********INFO : Value of Node [" + xpathOfNode + "] as \""
								+ valueToBeCompared + "\" has been verified successfully.");
						logger.info("*********INFO : Value of Node [" + xpathOfNode + "] as \"" + valueToBeCompared
								+ "\" has been verified successfully.");
					} else {
						result = false;
						ExtentLogger.info("*********INFO : CompareEquals is unsuccessful for node [" + xpathOfNode + "]"
								+ "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
						logger.info("*********INFO : CompareEquals is unsuccessful for node [" + xpathOfNode + "]"
								+ "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
					}
				}
			}

			else {
				ExtentLogger.info("*********ERROR : Node [" + xpathOfNode + "] is not present ");
				logger.info("*********ERROR : Node [" + xpathOfNode + "] is not present ");
				result = false;
			}
		} catch (Exception e) {
			ExtentLogger.error(e);
			e.printStackTrace();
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
				logger.info("*********ERROR : Node [" + xpathOfNode + "] is not present ");
				result = false;
			}
		} catch (Exception e) {
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return result;
	}

}
