package com.api.framework.httpUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Map;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpOptions;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpTrace;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.api.framework.common.PropertyHolder;
import com.api.framework.javaUtils.TestContext;

public class RestHttpHandler {
	
	private static final Logger logger = LoggerFactory.getLogger(RestHttpHandler.class);

	/**
	 * This method will execute the request REST Http method and will return Response received from Server
	 * @param httpRestMethod - REST HTTP Method to be executed
	 * @param request - Request template to be sent to server
	 * @param uri - Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext to execute ntlm authentication api else null
	 * @param multipartEntity - HttpEntity for file upload
	 * @return httpResponseFromServer as String
	 */
	public String getHttpResponseUsingHttpRestMethod(String httpRestMethod, String request, String uri,
			Map<String, String> headerMap, HttpContext localContext, HttpEntity multipartEntity, UrlEncodedFormEntity urlEncodedFormEntity) {

		if (httpRestMethod.isEmpty())
			return null;
		String httpResponseFromServer = "";
		switch (httpRestMethod) {
		case "GET":
			httpResponseFromServer = sendGetRestApiToServer(uri, headerMap, localContext);
			break;

		case "POST":
			httpResponseFromServer = sendPostRestApiToServer(request, uri, headerMap, localContext, multipartEntity, urlEncodedFormEntity);
			break;

		case "PUT":
			httpResponseFromServer = sendPutRestApiToServer(request, uri, headerMap, localContext);
			break;

		case "DELETE":
			if(null!= request) {
				httpResponseFromServer = sendDeleteRestApiToServer(request, uri, headerMap, localContext);
			} else
				httpResponseFromServer = sendDeleteRestApiToServer(uri, headerMap, localContext);
			break;
			
		case "PATCH":
			httpResponseFromServer = sendPatchRestApiToServer(request, uri, headerMap, localContext);
			break;
			
		case "OPTIONS":
			httpResponseFromServer = sendOptionsRestApiToServer(uri, localContext);
			break;
			
		case "HEAD":
			httpResponseFromServer = sendHeadRestApiToServer(uri, localContext);
			break;
			
		case "TRACE":
			httpResponseFromServer = sendTraceRestApiToServer(uri, localContext);
			break;
		}

		return httpResponseFromServer;

	}
	

	/**
	 * This method will execute the request REST Http method And will download image
	 * @param httpRestMethod - REST HTTP Method to be executed
	 * @param request - Request template to be sent to server
	 * @param uri - Service endpoint or base URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param fileName - Name of with which you want to download the file
	 * @return httpResponseFromServer as String
	 */
	public String getHttpResponseAsImageUsingHttpRestMethod(String httpRestMethod, String request, String uri,
			Map<String, String> headerMap, String fileName) {

		if (httpRestMethod.isEmpty())
			return null;
		String httpResponseFromServer = "";
		switch (httpRestMethod) {

		case "POST":
			httpResponseFromServer = sendPostRestApiToServerAndDownloadImage(request, uri, headerMap, fileName);
			break;

		}
		return httpResponseFromServer;

	}
	
	
	public String sendPostRestApiToServerAndDownloadImage(String request, String uri, Map<String, String> headerMap,
			String fileName) {
		String user = System.getProperty("user.name");
		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpPost httpPostRequest = new HttpPost(uri);
		CloseableHttpResponse closeableHttpResponse;
		int statusCode = 0;
		if (headerMap.isEmpty()) {
			httpPostRequest.setHeader("content-type", "application/json");
		} else {
			for (String headerKey : headerMap.keySet())
				httpPostRequest.setHeader(headerKey, headerMap.get(headerKey));
		}
		String httpPostResponse = "";
		StringEntity entity;

		try {
			if (request != null) {
				entity = new StringEntity(request, StandardCharsets.UTF_8);
				httpPostRequest.setEntity(entity);
			}
			closeableHttpResponse = httpClient.execute(httpPostRequest);
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);

			HttpEntity responseEntity = closeableHttpResponse.getEntity();
			InputStream is = responseEntity.getContent();

			FileOutputStream fos = new FileOutputStream(new File(fileName));

			int inByte;
			while ((inByte = is.read()) != -1) {
				fos.write(inByte);
			}

			is.close();
			fos.close();
		} catch (UnsupportedOperationException | IOException e1) {
			e1.printStackTrace();
		}

		return httpPostResponse;
	}

	
	/**
	 * This method will execute GET Rest Http Method
	 * @param uri - Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext to execute ntlm authentication api else null
	 * @return httpGetResponse as String
	 */
	public String sendGetRestApiToServer(String uri,Map<String, String> headerMap, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpGet httpGetRequest = new HttpGet(uri);
		String httpGetResponse = "";
		int statusCode=0;
		CloseableHttpResponse closeableHttpResponse;
		if (headerMap.isEmpty()) {
			httpGetRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpGetRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		try {
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpGetRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpGetRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpGetResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			e.printStackTrace();
		}
		return httpGetResponse;
	}
	
	/**
	 * This method will execute POST REST Http Method and return the http response
	 * @param request - Request template to be sent to server
	 * @param uri - Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext in case of NTLM authentication else null
	 * @param multipartEntity - Entity for file upload
	 * @return httpPostResponse as String
	 */
	public String sendPostRestApiToServer(String request, String uri, Map<String, String> headerMap, HttpContext localContext, HttpEntity multipartEntity, UrlEncodedFormEntity urlEncodedFormEntity) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpPost httpPostRequest = new HttpPost(uri);
		CloseableHttpResponse closeableHttpResponse;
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
			if(null != multipartEntity)
				httpPostRequest.setEntity(multipartEntity);
			
			if(null != urlEncodedFormEntity)
				httpPostRequest.setEntity(urlEncodedFormEntity);
			
			if (request != null) {
				entity = new StringEntity(request,StandardCharsets.UTF_8);
				httpPostRequest.setEntity(entity);
			}
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpPostRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpPostRequest);
			}
					
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			//getContentTypeFromHttpResponse(closeableHttpResponse);
			httpPostResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			e1.printStackTrace();
		}

		return httpPostResponse;
	}

	/**
	 * This method will execute PUT REST Http Method
	 * @param request - Request template to be sent to server
	 * @param uri - Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext to execute ntlm authentication api else null
	 * @return httpPutResponse as String
	 */
	public String sendPutRestApiToServer(String request, String uri, Map<String, String> headerMap, HttpContext localContext) {
		CloseableHttpClient httpClient = getHttpClient();
		HttpPut httpPutRequest = new HttpPut(uri);
		CloseableHttpResponse closeableHttpResponse;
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
			entity = new StringEntity(request,StandardCharsets.UTF_8);
			httpPutRequest.setEntity(entity);
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpPutRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpPutRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpPutResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		return httpPutResponse;
	}

	/**
	 * This method will execute DELETE REST Http Method
	 * @param uri - This is the Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext to execute ntlm authentication api
	 * @return httpDeleteResponse as String
	 */
	public String sendDeleteRestApiToServer(String uri,Map<String, String> headerMap, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpDelete httpDeleteRequest = new HttpDelete(uri);
		String httpDeleteResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		if (headerMap.isEmpty()) {
			httpDeleteRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpDeleteRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		int statusCode=0;
		
		try {
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpDeleteRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpDeleteRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpDeleteResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpDeleteResponse;
	}
	
	/**
	 * This method will execute DELETE REST Http Method with Body
	 * @param request - Request template to be sent to server
	 * @param uri - This is the Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - This is use to execute ntlm authentication api     
	 * @return String - httpPostResponse of type string
	 */
	public String sendDeleteRestApiToServer(String request, String uri,Map<String, String> headerMap, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpDeleteWithBody httpDeleteRequest = new HttpDeleteWithBody(uri);
		String httpDeleteResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		if (headerMap.isEmpty()) {
			httpDeleteRequest.setHeader("content-type", "application/json");
		} else {
			for (String hederKey : headerMap.keySet())
				httpDeleteRequest.setHeader(hederKey, headerMap.get(hederKey));
		}
		int statusCode=0;
		
		StringEntity entity;

		try {
			entity = new StringEntity(request,StandardCharsets.UTF_8);
			httpDeleteRequest.setEntity(entity);
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpDeleteRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpDeleteRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpDeleteResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			e.printStackTrace();
		}
		return httpDeleteResponse;
	}

	/**
	 * This method will execute OPTIONS REST Http Method
	 * @param uri - This is the Service endpoint URI
	 * @param localContext - HttpContext to execute ntlm authentication api else null
	 * @return httpOptionsResponse as String
	 */
	public String sendOptionsRestApiToServer(String uri, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpOptions httpOptionsRequest = new HttpOptions(uri);
		String httpOptionsResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		int statusCode=0;
		
		try {
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpOptionsRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpOptionsRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpOptionsResponse = getStringFromInputStream(
					new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			e.printStackTrace();
		}
		return httpOptionsResponse;
	}

	/**
	 * This method will execute HEAD REST Http Method
	 * @param uri - This is the Service endpoint URI
	 * @param localContext - HttpContext to execute ntlm authentication api
	 * @return httpHeadResponse as String
	 */
	public String sendHeadRestApiToServer(String uri, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpHead httpHeadRequest = new HttpHead(uri);
		String httpHeadResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		int statusCode=0;
		
		try {
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpHeadRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpHeadRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			httpHeadResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpHeadResponse;
	}

	/**
	 * This method will execute PATCH REST Http Method
	 * @param request - Request template to be sent to server
	 * @param uri - This is the Service endpoint URI
	 * @param headerMap - This is the map which will contain header parameter and values in key value pairs
	 * @param localContext - HttpContext to execute ntlm authentication api
	 * @return httpPatchResponse as String
	 */
	public String sendPatchRestApiToServer(String request, String uri, Map<String, String> headerMap, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpPatch httpPatchRequest = new HttpPatch(uri);
		CloseableHttpResponse closeableHttpResponse;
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
			entity = new StringEntity(request,StandardCharsets.UTF_8);
			httpPatchRequest.setEntity(entity);
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpPatchRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpPatchRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpPatchResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e1) {
			e1.printStackTrace();
		}

		return httpPatchResponse;
	}

	/**
	 * This method will execute TRACE REST Http Method
	 * @param uri - This is the Service endpoint URI
	 * @param localContext - HttpContext to execute ntlm authentication api
	 * @return httpPatchResponse as String
	 */
	public String sendTraceRestApiToServer(String uri, HttpContext localContext) {

		CloseableHttpClient httpClient = getHttpClient();
		HttpTrace httpTraceRequest = new HttpTrace(uri);
		
		String httpPatchResponse = "";
		CloseableHttpResponse closeableHttpResponse;
		int statusCode=0;
		try {
			if(null != localContext) {
				httpClient = HttpClientBuilder.create().setDefaultCredentialsProvider(TestContext.getCredsProvider()).build();
				closeableHttpResponse = httpClient.execute(httpTraceRequest,localContext);
			}else {
				closeableHttpResponse = httpClient.execute(httpTraceRequest);
			}
			statusCode = closeableHttpResponse.getStatusLine().getStatusCode();
			RestHttpResponseHolder.setStatusCode(statusCode);
			RestHttpResponseHolder.setCloseableHttpResponse(closeableHttpResponse);
			httpPatchResponse = getStringFromInputStream(new InputStreamReader(closeableHttpResponse.getEntity().getContent()));
		} catch (UnsupportedOperationException | IOException e) {
			e.printStackTrace();
		}
		return httpPatchResponse;
	}

	/**
	 * This method will extract String response into String from InputStreamReader
	 * @param is InputStreamReader
	 * @return sb StringBuilder as String
	 */
	private String getStringFromInputStream(InputStreamReader is) {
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
	
	public String getMessageFormatFromHttpResponseContentType(CloseableHttpResponse closeableHttpResponse) {
		
		String contentType="";
		String messageFormat="";
		Header[] contentTypeHeader = closeableHttpResponse.getHeaders("Content-Type");
		if (contentTypeHeader != null && contentTypeHeader.length > 0) {
			contentType=contentTypeHeader[0].getValue();
			if(contentType.contains("xml")) {
				messageFormat="XML";
			}else if(contentType.contains("json")) {
				messageFormat="JSON";
			}
		}
		return messageFormat;
			
	}
	
private CloseableHttpClient getHttpClient() {
		
		CloseableHttpClient httpClient = null;
		
		String PROXY_ENABLED = PropertyHolder.testSuiteConfigurationsProperties.getProperty("PROXY_ENABLED");
		String enableSSLAuth = PropertyHolder.testSuiteConfigurationsProperties.getProperty("enable.ssl.cert.authentication");
		
		if (null != PROXY_ENABLED && "Y".equalsIgnoreCase(PROXY_ENABLED)) {
			logger.info("Connecting to google API via proxy.");
			String PROXY_HOST = PropertyHolder.testSuiteConfigurationsProperties.getProperty("PROXY_HOST");
			String PROXY_PORT = PropertyHolder.testSuiteConfigurationsProperties.getProperty("PROXY_PORT");
			String USERNAME = PropertyHolder.testSuiteConfigurationsProperties.getProperty("PROXY_USERNAME");
			String PASSWORD = PropertyHolder.testSuiteConfigurationsProperties.getProperty("PROXY_PASSWORD");
			ProxyClient proxyClient = new ProxyClient();
			proxyClient.setProxyHost(PROXY_HOST);
			proxyClient.setProxyPort(Integer.parseInt(PROXY_PORT));
			if (null != USERNAME && null != PASSWORD) {
				proxyClient.setUserName(USERNAME);
				proxyClient.setPassword(PASSWORD);
			}
			try {
				httpClient = (CloseableHttpClient) proxyClient.getClient();
			} catch (KeyManagementException e) {
				e.printStackTrace();
			} catch (KeyStoreException e) {
				e.printStackTrace();
			} catch (NoSuchAlgorithmException e) {
				e.printStackTrace();
			}
		} else if(null != enableSSLAuth && "yes".equalsIgnoreCase(enableSSLAuth)) {
			logger.info("Authenticating API Endpoints using SSL Certificates!");
			String keyStoreFilePath = PropertyHolder.testSuiteConfigurationsProperties.getProperty("key.store.file.path");
			String keyStoreFilePassword = PropertyHolder.testSuiteConfigurationsProperties.getProperty("key.store.file.password");
			String trustStoreFilePath = PropertyHolder.testSuiteConfigurationsProperties.getProperty("trust.store.file.path");
			String trustStoreFilePassword = PropertyHolder.testSuiteConfigurationsProperties.getProperty("trust.store.file.password");

			SSLContext sslContext = null;
			try {
				KeyStore clientStore = KeyStore.getInstance("PKCS12");
				clientStore.load(new FileInputStream(new File(keyStoreFilePath)),
						keyStoreFilePassword.toCharArray());
				KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
				kmf.init(clientStore, keyStoreFilePassword.toCharArray());
				KeyManager[] kms = kmf.getKeyManagers();

				// Assuming that you imported the CA Cert "Subject: CN=MBIIS CA, OU=MBIIS,
				// O=DAIMLER, C=DE" to your cacerts Store.
				KeyStore trustStore = KeyStore.getInstance("JKS");
				trustStore.load(new FileInputStream(trustStoreFilePath),
						trustStoreFilePassword.toCharArray());

				TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
				tmf.init(trustStore);
				TrustManager[] tms = tmf.getTrustManagers();

				sslContext = SSLContext.getInstance("TLS");
				sslContext.init(kms, tms, new SecureRandom());
			} catch (Exception e) {
				e.printStackTrace();
			}

			SSLConnectionSocketFactory socketfactory = new SSLConnectionSocketFactory(sslContext);

			HttpClientBuilder builder = HttpClientBuilder.create();
			builder.setSSLSocketFactory(socketfactory);

			httpClient = builder.build();
			
		} else
			httpClient = HttpClients.createDefault();

		return httpClient;
	}
	
	
}

class HttpDeleteWithBody extends HttpEntityEnclosingRequestBase {
	public static final String METHOD_NAME = "DELETE";

	public String getMethod() {
		return METHOD_NAME;
	}

	public HttpDeleteWithBody(final String uri) {
		super();
		setURI(URI.create(uri));
	}

	public HttpDeleteWithBody(final URI uri) {
		super();
		setURI(uri);
	}

	public HttpDeleteWithBody() {
		super();
	}
}
