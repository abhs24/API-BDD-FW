package com.api.framework.qTest;

import java.io.File;
import java.io.FileInputStream;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.reporting.ExtentLogger;

public class EncodingAPI {
	
	private static final Logger logger = LoggerFactory.getLogger(EncodingAPI.class);
	public static String encodeFileToBase64Binary(String fileName) {
		String encodedfile = null;
		try {
			String resultFolderPath = System.getProperty("user.dir");
			String resultsPath = FilenameUtils.concat(resultFolderPath, fileName);
			String path = resultsPath.replace("\\", "/");
			String updatedPath = path.replace("results/results", "results");
			String detailedFileName = updatedPath.replace("/", "\\");
			File file = new File(detailedFileName);
			FileInputStream fileInputStreamReader = new FileInputStream(file);
			byte[] bytes = new byte[(int) file.length()];
			fileInputStreamReader.read(bytes);
			fileInputStreamReader.close();
			encodedfile = new String(Base64.encodeBase64(bytes), "UTF-8");
		} catch (Exception e) {
			//ExtentLogger.info("<font size='2' color='Orange'> <b>WARNING!!!</b></font></color>"+" QTest attachment file not found!!! please check the file path	: " + fileName);
			logger.info("QTest attachment file not found!!! please check the file path	: " + fileName);
		}

		return encodedfile;
	}
	
	
	/**
	 * This method is used to encode String data into Base64 format
	 * @param strTestStepResult - Pass String data as an input
	 * @return String - Return encoded data in String format
	 */
	public static String encodeInputStringToBase64Binary(String strTestStepResult) {
		byte[] encodedBytes = null;
		try {

			encodedBytes = Base64.encodeBase64(strTestStepResult.getBytes());

		} catch (Exception e) {
			ExtentLogger.info("<font size='2' color='Orange'> <b>WARNING!!!</b></font></color>"
					+ " Unable to encode Test Step Result into Base64. Please check the Test Step Result Step once.");
		}

		return new String(encodedBytes);
	}
	
	
}
