package com.api.framework.common;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.dbcp.BasicDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;


public class DBUtils {

	private static final Logger logger = LoggerFactory.getLogger(DBUtils.class);
	private static String driver;
	private static String db_url;
	private static String db_username;
	private static String db_password;
	private static int db_pool_maxActive;
	private static int db_pool_maxIdle;
	private static BasicDataSource basicDataSourcePool = null;
	private static String output = "";
	private static ResultSet rs = null;
	private static PreparedStatement prepStmt = null;
	private static List<Map<String, Object>> listOfMap = null;
	
	static {
		if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required") != null && PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required").equalsIgnoreCase("yes")) {
			driver = PropertyHolder.testSuiteConfigurationsProperties.getProperty("driver.class.name");
			db_username = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbusername");
			db_password = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbpasssword");
			db_url = PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbUrl");
			db_pool_maxActive = Integer.parseInt(PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbPool.maxActive"));

			db_pool_maxIdle = Integer.parseInt(PropertyHolder.testSuiteConfigurationsProperties.getProperty("dbPool.maxIdle"));

			basicDataSourcePool = new BasicDataSource();
			basicDataSourcePool.setDriverClassName(driver);
			basicDataSourcePool.setUrl(db_url);
			basicDataSourcePool.setUsername(db_username);
			basicDataSourcePool.setPassword(db_password);

			/*
			 * The cap on the total number of object instances managed by the pool. Negative values mean that there is no limit to
			 * the number of objects allocated by the pool.
			 */
			basicDataSourcePool.setMaxActive(db_pool_maxActive);

			/*
			 * Sets the cap on the number of "idle" instances in the pool.If maxIdle is set too low on heavily loaded systems it is
			 * possible you will see objects being destroyed and almost immediately new objects being created.
			 */
			basicDataSourcePool.setMaxIdle(db_pool_maxIdle);

			logger.info("DB Connection pool has been initialized...");

			printDbPoolStatus();
		} else {
			logger.info("'database.testing.required' flag is set to 'no' or missing or is invalid in 'test-suite-config.properties' file. If you want to perform database testing, please set 'database.testing.required' property as 'yes'.");
		}
	}

	/**
	 * This method is used to get connection from pool which can be used by parallel running threads and is thread safe
	 * 
	 */
	public static void printDbPoolStatus() {
		if (PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required") != null && PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required").equalsIgnoreCase("yes")) {
			logger.info(("Max.: " + basicDataSourcePool.getMaxActive() + "; Active: " + basicDataSourcePool.getNumActive() + "; Idle: " + basicDataSourcePool.getNumIdle()));
		} else {
			logger.info("'database.testing.required' flag is set to 'no' or missing or is invalid in 'test-suite-config.properties' file. If you want to perform database testing, please set 'database.testing.required' property as 'yes'.");
		}
	}

	/**
	 * This method is used to get connection from pool which can be used by parallel running threads and is thread safe
	 * @return connection - Object of SQL connection
	 * @throws SQLException - Thrown when connection is not successful due to several reasons
	 */
	public static Connection getPoolConnection() throws SQLException {

		Connection con = null;
		if (basicDataSourcePool != null && PropertyHolder.testSuiteConfigurationsProperties.getProperty("database.testing.required").equalsIgnoreCase("yes")) {
			logger.info("********INFO DB Connection retrived from database pool...");
			con = basicDataSourcePool.getConnection();
		}
		return con;
	}

	/**
	 * This method is used to clear any idle connections in the pool and close the pool and can be called at the end of
	 * suite execution
	 * @throws Exception - Any Exception which might occurs
	 */
	public static void closePool() throws Exception {

		basicDataSourcePool.close();
		printDbPoolStatus();
		logger.info("********INFO DB pool has been cleared and closed successfully.");
	}

	/**
	 * This method is used to execute SQL queries which include both SELECT and UPDATE queries
	 * @param con - Connection retrieved from pool using getPoolConnection
	 * @param query - SQL query in String format
	 * @return output - Output of the query as String
	 */
	public static String executeQuery(Connection con, String query) {

		try {
			prepStmt = con.prepareStatement(query);
			boolean query_exec_status = prepStmt.execute(query);
			if (query_exec_status) { // this will be true when query is Select
				rs = prepStmt.getResultSet();
				while (rs.next()) {
					output = rs.getString(1);
					logger.info("********** in executeQuery - output of query : " + output);
				}
			} else {
				int count = prepStmt.getUpdateCount(); // this is for update query
				if (count > 0) {
					logger.info("********** in executeQuery - DB Record has been updated...");
				}
			}
		} catch (Exception sqlException) {
			sqlException.printStackTrace();
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
				if (prepStmt != null) {
					prepStmt.close();
				}
				if (con != null) {
					con.close();
				}
			} catch (Exception sqlException) {
				sqlException.printStackTrace();
			}
		}
		logger.info("********** in executeQuery - DB Operation Completed...");
		printDbPoolStatus();
		return output;
	}

	/**
	 * This method is used to execute SELECT queries and return all the rows/records in List of Map Object
	 * @param con - Connection retrieved from pool using getPoolConnection
	 * @param query - SQL query in String format
	 * @return listOfMap - Result of execution as Map
	 */
	public static List<Map<String, Object>> executeQueryAndReturnResultInListOfMaps(Connection con, String query) {
		listOfMap = new ArrayList<Map<String, Object>>();
		try {
			prepStmt = con.prepareStatement(query);
			boolean query_exec_status = prepStmt.execute(query);
			if (query_exec_status) { // this will be true when query is Select
				rs = prepStmt.getResultSet();

				ResultSetMetaData md = rs.getMetaData();
				int columns = md.getColumnCount();

				while (rs.next()) {
					Map<String, Object> row = new HashMap<String, Object>(columns);
					// each record's column name and column value is stored in map first and then added to List
					for (int i = 1; i <= columns; ++i) {
						row.put(md.getColumnName(i), rs.getObject(i));
					}
					listOfMap.add(row);
				}
			} else
				logger.info("********** in executeQueryAndReturnResultInListOfMaps - Query is not a valid Select Query. If you want to update the records please use method 'executeQuery(con, query)'");

		} catch (SQLException sqlException) {
			sqlException.printStackTrace();
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
				if (prepStmt != null) {
					prepStmt.close();
				}
				if (con != null) {
					con.close();
				}
			} catch (Exception sqlException) {
				sqlException.printStackTrace();
			}
		}

		logger.info("********** in executeQueryAndReturnResultInListOfMaps - DB Operation Completed...");
		printDbPoolStatus();
		return listOfMap;

	}

	/**
	 * This method is used to execute SELECT queries and return all the rows/records in JSON Object
	 * @param con - Connection retrieved from pool using getPoolConnection
	 * @param query - SQL query to be executed in String format
	 * @return json - Result of query execution, JSON object as String
	 */
	public static String executeQueryAndReturnResultInJson(Connection con, String query){
		listOfMap = new ArrayList<Map<String, Object>>();
		try {
			prepStmt = con.prepareStatement(query);
			boolean query_exec_status = prepStmt.execute(query);
			if (query_exec_status) { // this will be true when query is Select
				rs = prepStmt.getResultSet();

				ResultSetMetaData md = rs.getMetaData();
				int columns = md.getColumnCount();
				while (rs.next()) {
					Map<String, Object> row = new HashMap<String, Object>(columns);
					for (int i = 1; i <= columns; ++i) {
						row.put(md.getColumnName(i), rs.getObject(i));
					}
					listOfMap.add(row);
				}
			} else
				logger.info("********** in executeQueryAndReturnResultInJson - Query is not a valid Select Query. If you want to update the records please use method 'executeQuery(con, query)'");

		} catch (SQLException sqlException) {
			sqlException.printStackTrace();
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
				if (prepStmt != null) {
					prepStmt.close();
				}
				if (con != null) {
					con.close();
				}
			} catch (Exception sqlException) {
				sqlException.printStackTrace();
			}
		}

		logger.info("********** in executeQueryAndReturnResultInJson - DB Operation Completed...");
		printDbPoolStatus();
		return new Gson().toJson(listOfMap);
	}
}
