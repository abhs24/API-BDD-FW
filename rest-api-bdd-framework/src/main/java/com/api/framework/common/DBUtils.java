package com.api.framework.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DBUtils {

	private static final Logger logger = LoggerFactory.getLogger(DBUtils.class);
	private static String dbUrl;
	private static String userName;
	private static String password;

	private static List<DBConnection> dbPool = new ArrayList<DBConnection>();

	private static Connection conn;

	public static void createConnection() {
		if (null == conn) {
			try {

				String driverClassName = PropertyHolder.testSuiteConfigurationsProperties.getProperty("driver.class.name");
				userName = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbusername");
				password = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbpasssword");
				String connectionPoolSize = PropertyHolder.testSuiteConfigurationsProperties.getProperty("connection.active");
				dbUrl = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbUrl");
				logger.info("********** in getConnection : connection is not yet created, creating first time.");
				Class.forName(driverClassName);
				logger.info("********** in getConnection: Connection driver ...");
				int intConnectionPoolSize = Integer.parseInt(connectionPoolSize);
				if (intConnectionPoolSize > 20) {
					logger.warn("connnection Size is greated then 20 which is MAX hence setting the value to 20");
					intConnectionPoolSize = 20;
				}
				if (connectionPoolSize != null) {
					for (int i = 0; i < intConnectionPoolSize; i++) {
						dbPool.add(new DBConnection(DriverManager.getConnection(dbUrl, userName, password), false));

					}
				} else {
					dbPool.add(new DBConnection(DriverManager.getConnection(dbUrl, userName, password), false));
					dbPool.add(new DBConnection(DriverManager.getConnection(dbUrl, userName, password), false));
				}

			} catch (Exception e) {
				logger.error("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! Unable to create connection \n\n\n");
				e.printStackTrace();
			}
		}
		logger.info("********** in getConnection : connection is already exists, rending it back.");
	}

	public static DBConnection getDBConnection() {

		if (dbPool.size() < 1)
			DBUtils.createConnection();

		for (DBConnection dbConnection : dbPool) {
			if (!dbConnection.isActive()) {
				dbConnection.setActive(true);
				return dbConnection;
			}

		}
		return null;
	}

}
