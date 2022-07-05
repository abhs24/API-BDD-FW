package com.api.framework.common;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

public class QRCodeReader {

	/**
	 * This method will get path of QR code image and give output data in JSON format
	 * @param path - Path of QR Code image
	 * @return JSONObject - Result in Json format
	 * @throws FileNotFoundException FileNotFoundException
	 * @throws IOException IOException 
	 * @throws NotFoundException NotFoundException
	 */
	public static JSONObject readQRCode(String path)
			throws FileNotFoundException, IOException, NotFoundException {

		BinaryBitmap binaryBitmap = new BinaryBitmap(
				new HybridBinarizer(new BufferedImageLuminanceSource(ImageIO.read(new FileInputStream(path)))));

		Result result = new MultiFormatReader().decode(binaryBitmap);
		
		JSONObject json = new JSONObject();
		
		String[] keyNode = result.getText().split(",");
		for (String node : keyNode) {
			String[] keyValue = node.split(":");
			json.put(keyValue[0], keyValue[1]);
		}
		return json;
	}
}
