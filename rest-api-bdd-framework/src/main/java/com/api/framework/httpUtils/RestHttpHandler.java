package com.api.framework.httpUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpOptions;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpTrace;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

public class RestHttpHandler {

	/**
	 * This method will execute the request REST Http method And will return
	 * Response received from Server
	 * 
	 * @param String httpRestMethod - REST HTTP Method to be executed
	 * @param String request - Request template to be sent to server
	 * @param String uri - This is the Service endpoint URI
	 */
	public String getHttpResponseUsingHttpRestMethod(String httpRestMethod, String request, String uri,
			Map<String, String> headerMap) {

		if (httpRestMethod.isEmpty())
			return null;
		String httpResponseFromServer = "";
		switch (httpRestMethod) {
		case "GET":
			httpResponseFromServer = sendGetRestApiToServer(uri,headerMap);
			break;

		case "POST":
			httpResponseFromServer = sendPostRestApiToServer(request, uri, headerMap);
			break;

		case "PUT":
			httpResponseFromServer = sendPutRestApiToServer(request, uri, headerMap);
			break;

		case "DELETE":
			httpResponseFromServer = sendDeleteRestApiToServer(uri,headerMap);
			break;
			
		case "PATCH":
			httpResponseFromServer = sendPatchRestApiToServer(request, uri, headerMap);
			break;
			
		case "OPTIONS":
			httpResponseFromServer = sendOptionsRestApiToServer(uri);
			break;
			
		case "HEAD":
			httpResponseFromServer = sendHeadRestApiToServer(uri);
			break;
			
		case "TRACE":
			httpResponseFromServer = sendTraceRestApiToServer(uri);
			break;
		}

		return httpResponseFromServer;

	}

	/**
	 * This method will execute GET Rest Http Method
	 * 
	 * @param String uri - This is the Service endpoint URI
	 */
	public String sendGetRestApiToServer(String uri,Map<String, String> headerMap) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpGet httpGetRequest = new HttpGet(uri);
		String httpGetResponse = "";
		int statusCode=0;
		CloseableHttpResponse httpResponse;
		if (headerMap.isEmpty()) {
			httpGetRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpGetRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		try {
			httpResponse = httpClient.execute(httpGetRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpGetResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpGetResponse;
	}

	/**
	 * This method will execute POST REST Http Method
	 * 
	 * @param String request - This is the Request template which will be sent to
	 *               server
	 * @param String uri - This is the Service endpoint URI
	 * @param String headerMap - This is the map which will contain header parameter
	 *               and values in key value pairs
	 */
	public static String sendPostRestApiToServer(String request, String uri, Map<String, String> headerMap) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpPost httpPostRequest = new HttpPost(uri);
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		if (headerMap.isEmpty()) {
			httpPostRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpPostRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		String httpPostResponse = "";
		StringEntity entity;

		try {
			entity = new StringEntity(request);
			httpPostRequest.setEntity(entity);
			httpResponse = httpClient.execute(httpPostRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpPostResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		return httpPostResponse;
	}

	/**
	 * This method will execute PUT REST Http Method
	 * 
	 * @param String request - Request template to be sent to server
	 * @param String uri - This is the Service endpoint URI
	 * @param String headerMap - This is the map which will contain header parameter
	 *               and values in key value pairs
	 */
	public String sendPutRestApiToServer(String request, String uri, Map<String, String> headerMap) {
		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpPut httpPutRequest = new HttpPut(uri);
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		
		if (headerMap.isEmpty()) {
			httpPutRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpPutRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		String httpPutResponse = "";
		StringEntity entity;

		try {
			entity = new StringEntity(request);
			httpPutRequest.setEntity(entity);
			httpResponse = httpClient.execute(httpPutRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpPutResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		return httpPutResponse;
	}

	/**
	 * This method will execute DELETE REST Http Method
	 * 
	 * @param String uri - This is the Service endpoint URI
	 */
	public String sendDeleteRestApiToServer(String uri,Map<String, String> headerMap) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpDelete httpDeleteRequest = new HttpDelete(uri);
		String httpDeleteResponse = "";
		CloseableHttpResponse httpResponse;
		if (headerMap.isEmpty()) {
			httpDeleteRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpDeleteRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		int statusCode=0;
		
		try {
			httpResponse = httpClient.execute(httpDeleteRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpDeleteResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpDeleteResponse;
	}

	/**
	 * This method will execute OPTIONS REST Http Method
	 * 
	 * @param String uri - This is the Service endpoint URI
	 */
	public String sendOptionsRestApiToServer(String uri) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpOptions httpOptionsRequest = new HttpOptions(uri);
		String httpOptionsResponse = "";
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		
		try {
			httpResponse = httpClient.execute(httpOptionsRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpOptionsResponse = getStringFromInputStream(
					new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpOptionsResponse;
	}

	/**
	 * This method will execute HEAD REST Http Method
	 * 
	 * @param String uri - This is the Service endpoint URI
	 */
	public String sendHeadRestApiToServer(String uri) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpHead httpHeadRequest = new HttpHead(uri);
		String httpHeadResponse = "";
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		
		try {
			httpResponse = httpClient.execute(httpHeadRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpHeadResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpHeadResponse;
	}

	/**
	 * This method will execute PATCH REST Http Method
	 * 
	 * @param String request - Request template to be sent to server
	 * @param String uri - This is the Service endpoint URI
	 * @param String headerMap - This is the map which will contain header parameter
	 *               and values in key value pairs
	 */
	public String sendPatchRestApiToServer(String request, String uri, Map<String, String> headerMap) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpPatch httpPatchRequest = new HttpPatch(uri);
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		
		if (headerMap.isEmpty()) {
			httpPatchRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpPatchRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		String httpPatchResponse = "";
		StringEntity entity;

		try {
			entity = new StringEntity(request);
			httpPatchRequest.setEntity(entity);
			httpResponse = httpClient.execute(httpPatchRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpPatchResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		return httpPatchResponse;
	}

	/**
	 * This method will execute TRACE REST Http Method
	 * 
	 * @param String uri - This is the Service endpoint URI
	 */
	public String sendTraceRestApiToServer(String uri) {

		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpTrace httpTraceRequest = new HttpTrace(uri);
		
		String httpPatchResponse = "";
		CloseableHttpResponse httpResponse;
		int statusCode=0;
		try {
			httpResponse = httpClient.execute(httpTraceRequest);
			statusCode = httpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpPatchResponse = getStringFromInputStream(new InputStreamReader(httpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpPatchResponse;
	}

	/**
	 * This method will extract String response into String from InputStreamReader
	 *
	 * @param InputStreamReader
	 */

	public static String getStringFromInputStream(InputStreamReader is) {
		BufferedReader br = null;
		StringBuilder sb = new StringBuilder();

		String str;
		try {

			br = new BufferedReader(is);
			while ((str = br.readLine()) != null) {
				sb.append(str);
			}

		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (br != null) {
				try {
					br.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return sb.toString();
	}

}