package com.api.framework.httpUtils;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.ConnectionConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.DefaultProxyRoutePlanner;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.TrustStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ProxyClient {
    private String proxyHost;
    private int proxyPort;
    private String userName;
    private String password;
    
	private static String HARD_TIMEOUT = "3600";
	private static final Logger logger = LoggerFactory.getLogger(ProxyClient.class);


    /**
     * This method will set up the proxy with host and Port and get you the client
     * @return client - Http Client
     * @throws KeyStoreException - Thrown when Key store failed to translate password for alias
     * @throws NoSuchAlgorithmException - Thrown when MessageDigestSpi implementation for the specified algorithm is not available
     * @throws KeyManagementException - Thrown when the certificate is not found.
     */
    public HttpClient getClient() throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {
    	
    	int hardTimeout = Integer.parseInt(HARD_TIMEOUT);
    	
    	// Setting Request timeout to 30 Seconds
    	RequestConfig config = RequestConfig.custom().
    	  			  setConnectTimeout(hardTimeout * 1000).
    	  			  setConnectionRequestTimeout(hardTimeout * 1000).
    	  			  setSocketTimeout(hardTimeout * 1000).build();
    	ConnectionConfig connectionConfig = ConnectionConfig.custom().setBufferSize(4128).build();
    	HttpClientBuilder b = HttpClientBuilder.create().setDefaultRequestConfig(config);
    	HttpClients.custom().setDefaultConnectionConfig(connectionConfig).build();

        // setup a Trust Strategy that allows all certificates.
        //
        SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, new TrustStrategy() {
            public boolean isTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
                return true;
            }
        }).build();
        b.setSslcontext(sslContext);

        // don't check Hostnames, either.
        //      -- use SSLConnectionSocketFactory.getDefaultHostnameVerifier(), if you don't want to weaken
        HostnameVerifier hostnameVerifier = SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER;
        //need to create an SSL Socket Factory, to use our weakened "trust strategy"
        //and create a Registry, to register it.
        SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, hostnameVerifier);
        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                .register("https", sslSocketFactory)
                .build();

        // now, we create connection-manager using our Registry.
        //allows multi-threaded use
        PoolingHttpClientConnectionManager connMgr = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
        b.setConnectionManager(connMgr);


        if(proxyHost != null && !proxyHost.isEmpty() && Integer.toString(proxyPort) != null && ! Integer.toString(proxyPort).isEmpty()){
            HttpHost proxy = new HttpHost(proxyHost, proxyPort);
            logger.info("SETTING UP PROXY HOST AND PORT!");
            if(userName != null && !userName.isEmpty() && password != null && !password.isEmpty()){
            	logger.info("SETTING UP PROXY HOST/PORT/USERNAME/PASSWORD!");
                UsernamePasswordCredentials proxyAuthDetails=new UsernamePasswordCredentials(userName, password);
                CredentialsProvider proxyCredProvider=new BasicCredentialsProvider();
                proxyCredProvider.setCredentials(new AuthScope(proxy.getHostName(),proxy.getPort()), proxyAuthDetails);
                b.setDefaultCredentialsProvider(proxyCredProvider);
            }
            
            DefaultProxyRoutePlanner routePlanner = new DefaultProxyRoutePlanner(proxy);
            b.setRoutePlanner(routePlanner);
           
        }

        return b.build();
    }

    public void setProxyHost(String proxyHost) {
        this.proxyHost = proxyHost;
    }

    public String getProxyHost() {
        return proxyHost;
    }

    public int getProxyPort() {
        return proxyPort;
    }

    public void setProxyPort(int proxyPort) {
        this.proxyPort = proxyPort;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}