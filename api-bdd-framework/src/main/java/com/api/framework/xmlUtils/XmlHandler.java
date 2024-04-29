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

import com.api.framework.common.PropertyHolder;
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
	 * This method will parse XML file at specific location
	 * @param templatePath - Path of the file along with name
	 * @return templatePath - Parsed XML
	 */
	public static String parseXmlFile(String templatePath) {

		try {
			File inputFile = new File(templatePath);
			SAXReader reader = new SAXReader();
			objXmlDocument = reader.read(inputFile);
			templatePath = objXmlDocument.asXML();
		} catch (Exception e) {
			e.printStackTrace();
			loggerPrinter(false, "!!! Exception occurred while fetching request template at path '" + templatePath
					+ "'. Please check if the template is present or template name contains file extension");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
		return templatePath;
	}

	public static synchronized Document parseXmlRequestInStringFormat(String xmlReqMessage) {

		try {
			SAXReader reader = new SAXReader();
			objXmlReqDocument = reader.read(new InputSource(new StringReader(xmlReqMessage)));

		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception occurred while reading the XML request");
			ExtentLogger.error(e);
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
			loggerPrinter(false, "!!! Exception occurred while receiving response from server");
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
				loggerPrinter(true, "Value of Node [" + xpathOfNode + "] is \"" + nodeValue + "\"");
			} else {
				loggerPrinter(true, "Node [" + xpathOfNode + "] is not present in the response !!!");
			}

		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while fetching value of [" + xpathOfNode + "]");
			ExtentLogger.error(e);
		}
		return nodeValue;
	}

	/**
	 * This method will update the XMl node value
	 * 
	 * @param doc         - XML document as instance of Document
	 * @param xpathOfNode - xpath of node as String
	 * @param newValue    - Node value to be updated as String
	 */
	public static void updateNodeValue(Document doc, String xpathOfNode, String newValue) {

		try {
			Node node = doc.selectSingleNode(xpathOfNode);
			node.setText(newValue);
			loggerPrinter(true, "Value of Node [" + xpathOfNode + "] has been updated to \"" + newValue + "\"");
			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				formatXmlDocument(doc);
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while updating value of [" + xpathOfNode + "]");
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
	 * @param doc         - XML document as instance of Document
	 * @param xpathOfNode - xpath of node to be deleted as String
	 */
	public static void deleteNode(Document doc, String xpathOfNode) {
		try {
			Node nodeToBeDeleted = doc.selectSingleNode(xpathOfNode);
			nodeToBeDeleted.detach();
			loggerPrinter(true, "Node Deleted : [" + xpathOfNode + "] ");
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while deleting node [" + xpathOfNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
	}

	/**
	 * This method will add child node to given reference node. This should be used
	 * only if there is no child node
	 * 
	 * @param doc                  - XML document as instance of Document
	 * @param nodeName             - Name of the child node
	 * @param xpathOfReferenceNode - xpath of node to which child node has to be
	 *                             added
	 */
	public static void addChildNode(Document doc, String nodeName, String xpathOfReferenceNode) {
		try {
			Node node = doc.selectSingleNode(xpathOfReferenceNode);
			((Branch) node).addElement(nodeName).addText("");
			loggerPrinter(true, "Child Node '" + nodeName + "' Added to [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while addding Child Node '" + nodeName + "' to ["
					+ xpathOfReferenceNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
	}

	/**
	 * This method will add preceding sibling node to the given reference node
	 * 
	 * @param doc                  - XML document as instance of Document
	 * @param nodeName             - Name of the sibling node
	 * @param xpathOfReferenceNode - xpath of node to which sibling node has to be
	 *                             added
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void addNodeBeforeReferenceNode(Document doc, String nodeName, String xpathOfReferenceNode) {

		try {
			Node refNode = doc.selectSingleNode(xpathOfReferenceNode);
			Element parentElement = refNode.getParent();
			int index = parentElement.indexOf(refNode);
			DefaultElement newElement = new DefaultElement(nodeName, parentElement.getNamespace());
			newElement.add(new DefaultText(""));
			if (index > 0) {
//				List parentContent = doc.getRootElement().content();
				List parentContent = parentElement.content();
				if (parentContent != null) {
					parentContent.add(index - 1, newElement);
				}
			}
			loggerPrinter(true, "Node '" + nodeName + "' added before the node [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while adding node '" + nodeName + "' to the parent node of ["
					+ xpathOfReferenceNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
	}

	/**
	 * This method will add following sibling node to the given reference node
	 * 
	 * @param doc                  - XML document as instance of Document
	 * @param nodeName             - Name of the sibling node
	 * @param xpathOfReferenceNode - xpath of node to which sibling node has to be
	 *                             added
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void addNodeAfterReferenceNode(Document doc, String nodeName, String xpathOfReferenceNode) {

		try {
			Node refNode = doc.selectSingleNode(xpathOfReferenceNode);
			Element parentElement = refNode.getParent();
			int index = parentElement.indexOf(refNode);
			DefaultElement newElement = new DefaultElement(nodeName, parentElement.getNamespace());
			newElement.add(new DefaultText(""));
			if (index > 0) {
				List parentContent = parentElement.content();
				if (parentContent != null) {
					parentContent.add(index + 1, newElement);
				}
			}
			loggerPrinter(true, "Node '" + nodeName + "' added after the node [" + xpathOfReferenceNode + "] ");
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while adding node '" + nodeName + "' to the parent node of ["
					+ xpathOfReferenceNode + "]");
			ExtentLogger.error(e);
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
						loggerPrinter(result, "Value of Node [" + xpathOfNode + "] as \"" + actualRegex
								+ "\" has been matched successfully.");
					} else {
						result = false;
						loggerPrinter(result, "!!! Comparison is unsuccessful for node [" + xpathOfNode + "]"
								+ "Actual Value : " + actualValue + " Expected Match : " + actualRegex);
					}
				} else if (valueToBeCompared.contains("<<<CONTAINS_")) {
					// Implementation for checking substring in the response
					String actualValueToBeCompared = valueToBeCompared.replaceAll("CONTAINS_", "").replaceAll("<<<", "")
							.replaceAll(">>>", "");
					if (actualValue.contains(actualValueToBeCompared)) {
						result = true;
						loggerPrinter(result, "Value of Node [" + xpathOfNode + "] contains \""
								+ actualValueToBeCompared + "\" has been verified successfully.");
					} else {
						result = false;
						loggerPrinter(result,
								"!!! Comparison is unsuccessful for node [" + xpathOfNode + "]" + "Actual Value '"
										+ actualValue + "' doesnot contain " + actualValueToBeCompared + "'");
					}

				} else {
					if (actualValue.equalsIgnoreCase(valueToBeCompared)) {
						result = true;
						loggerPrinter(result, "Value of Node [" + xpathOfNode + "] as \"" + valueToBeCompared
								+ "\" has been verified successfully.");
					} else {
						result = false;
						loggerPrinter(result, "!!! Comparison is unsuccessful for node [" + xpathOfNode + "]"
								+ "Actual Value : " + actualValue + " Expected Value : " + valueToBeCompared);
					}
				}
			}

			else {
				loggerPrinter(true, "!!! Node [" + xpathOfNode + "] is not present ");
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
				loggerPrinter(true, "!!! Node [" + xpathOfNode + "] is not present ");
				result = false;
			}
		} catch (Exception e) {
			ExtentLogger.error(e);
			e.printStackTrace();
		}

		return result;
	}

	/**
	 * This method will print the logger based on the result
	 * 
	 * @param result  as Boolean
	 * @param message as String
	 */
	private static void loggerPrinter(Boolean result, String message) {

		if (result == true) {
			ExtentLogger.info(message);
			logger.info(message);
		} else {
			ExtentLogger.error(message);
			logger.error(message);
		}
	}

	/**
	 * This method will return the list of nodes matching with the given x-path
	 * 
	 * @param doc         - XML document
	 * @param xpathOfNode xpath for match
	 * @return list of nodes
	 */
	public static List<Node> getListOfMatchingXmlNodes(Document doc, String xpathOfNode) {
		return doc.selectNodes(xpathOfNode);
	}

	/**
	 * This method will add child node to given reference node. This should be used
	 * only if there is no child node
	 * 
	 * Usage : Upon adding child xml, if you're getting blank name space e.g.
	 * xmlns="" try to add parents or roots name space to you child xml. This will
	 * eliminate inserting blank name spaces
	 * 
	 * @param doc                  - Instance of XML Document
	 * @param xmlToBeAdded         - Child XML to be added
	 * @param xpathOfReferenceNode - xpath of node to which child xml has to be
	 *                             added
	 */
	public static void addChildxml(Document doc, String xmlToBeAdded, String xpathOfReferenceNode) {
		try {

			Document xmlDocument = parseXmlInStringFormat(xmlToBeAdded);
			Element elementTobeAdded = xmlDocument.getDocument().getRootElement();

			Node node = doc.selectSingleNode(xpathOfReferenceNode);
			((Branch) node).add(elementTobeAdded);
			loggerPrinter(true, "Child Node xml added to [" + xpathOfReferenceNode + "] ");
			if (null != PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
					&& PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.debug.logging")
							.equalsIgnoreCase("yes"))
				formatXmlDocument(doc);
		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception Occurred while addding child xml to [" + xpathOfReferenceNode + "]");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
	}

	/**
	 * This method will parse local xml string and return the xml doc for further
	 * processing
	 * 
	 * @param xmlMessage - XML message to be parsed into document
	 * @return xmlDocument - Output XML document
	 */
	public static synchronized Document parseXmlInStringFormat(String xmlMessage) {
		Document xmlDocument = null;
		try {
			SAXReader reader = new SAXReader();
			xmlDocument = reader.read(new InputSource(new StringReader(xmlMessage)));

		} catch (Exception e) {
			loggerPrinter(false, "!!! Exception occurred while reading the XML string");
			ExtentLogger.error(e);
			e.printStackTrace();
		}
		return xmlDocument;
	}

	/**
	 * This method will return true if the xpath is present in the xml else false
	 * 
	 * @param doc         - Instance of XML document
	 * @param xpathOfNode - Xpath of node to be checked for presence
	 * @return flag - Return True if node is present otherwise False
	 */
	public static boolean checkPresenceOfXmlNode(Document doc, String xpathOfNode) {
		Boolean flag = false;
		try {
			if (doc.toString() == null) {
				flag = false;
				loggerPrinter(false, "!!! XML String can not ne null. Please ensure to enter valid xmlString");
			}
			if (null != doc.selectSingleNode(xpathOfNode)) {
				flag = true;
				loggerPrinter(true, "XML path '" + xpathOfNode + "' found in the given xml string");
			} else {
				flag = false;
				loggerPrinter(false, "!!! XML path '" + xpathOfNode + "' doesn't exist in the given XML string");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}
}
