package com.client.test.stepDefs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.cucumber.java.en.Then;

public class ClientStepDefinitions {
	
	private static final Logger logger = LoggerFactory.getLogger(ClientStepDefinitions.class);
	
	@Then("the user adds client specific step definitions")
	public void the_user_adds_client_specific_step_definitions() {
	    // Write code here that turns the phrase above into concrete actions
		logger.info("************************Client Specific Step Definitions Executed***********************************************");
	}
	
}
