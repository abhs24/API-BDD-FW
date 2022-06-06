package com.client.test.stepDefs;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.api.framework.common.DBUtils;
import com.api.framework.javaUtils.TestContext;

import io.cucumber.java.en.Then;

public class ClientStepDefinitions {

	private static final Logger logger = LoggerFactory.getLogger(ClientStepDefinitions.class);

	@Then("the user adds client specific step definitions")
	public void the_user_adds_client_specific_step_definitions() {
		// Write code here that turns the phrase above into concrete actions
		logger.info("************************Client Specific Step Definitions Executed***********************************************");
	}

	@Then("I verify that transactionAmount in Database as {string} for {string}")
	public void i_verify_that_transactionAmount_as_for(String expectedAmount, String transaction_id)
			throws SQLException {
		// Write code here that turns the phrase above into concrete actions
		String query = "select AMOUNT from TRANSNOX_IOX.transaction where transaction_id='" + transaction_id + "'";
		String actualAmount = "";

		// DBUtils Implementation used
		Connection con = DBUtils.getPoolConnection();
		actualAmount = DBUtils.executeQuery(con, query);

		if (expectedAmount.equals(actualAmount)) {
			System.out.println("*************************PASS***************************");
			System.out.println("EX" + expectedAmount + "AC" + actualAmount);
		} else {
			System.out.println("!!!!!!!!!!!!!!!!!!!FAIL!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
			System.out.println("EX" + expectedAmount + "AC" + actualAmount);
			Assert.fail();
		}
	}

	@Then("I store the output of query in ListOfMaps")
	public void i_store_the_output_of_query_in_ListOfMaps() {
		String query = "select * from world.city where CountryCode = 'AFG' ";
		List<Map<String, Object>> listOfMapQueryResult = new ArrayList<Map<String, Object>>();
		Connection con;

		try {
			con = DBUtils.getPoolConnection();
			listOfMapQueryResult = DBUtils.executeQueryAndReturnResultInListOfMaps(con, query);
			System.out.println("*************************PASS***************************");

			for (Map<String, Object> map : listOfMapQueryResult)
				for (Map.Entry<String, Object> entry : map.entrySet())
					System.out.println("Data Key :-- " + entry.getKey() + ", Data Value :-- " + entry.getValue());

		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	@Then("I store the output of query in Json")
	public void i_store_the_output_of_query_in_Json() {
		String query = "select * from world.city where CountryCode = 'AFG' ";
		String jsonObject = "";
		Connection con;

		try {
			con = DBUtils.getPoolConnection();
			jsonObject = DBUtils.executeQueryAndReturnResultInJson(con, query);
			
			TestContext.getSoftAssert().assertEquals("HI", "JIM");
			System.out.println("*************************PASS***************************");
			System.out.println("Json Object :-- " + jsonObject);

		} catch (SQLException e) {
			e.printStackTrace();
		}

	}
}
