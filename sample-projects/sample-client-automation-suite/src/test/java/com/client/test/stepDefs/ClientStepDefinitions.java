package com.client.test.stepDefs;

import java.sql.Connection;
import java.sql.SQLException;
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
		logger.info(
				"************************Client Specific Step Definitions Executed***********************************************");
	}


	@Then("I verify that transactionAmount in Database as {string} for {string}")
	public void i_verify_that_transactionAmount_as_for(String expectedAmount, String transaction_id)
			throws SQLException {
		// Write code here that turns the phrase above into concrete actions
		String query = "select AMOUNT from TRANSNOX_IOX.transaction where transaction_id='" + transaction_id + "'";
		String actualAmount ="";
		
		//DBUtils Implementation used
		Connection con = DBUtils.getPoolConnection();
		actualAmount=DBUtils.executeQuery(con, query);

		if (expectedAmount.equals(actualAmount)) {
			System.out.println("*************************PASS***************************");
			System.out.println("EX" + expectedAmount + "AC" + actualAmount);
		} else {
			System.out.println("!!!!!!!!!!!!!!!!!!!FAIL!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
			System.out.println("EX" + expectedAmount + "AC" + actualAmount);
			Assert.fail();
		}
	}
}
