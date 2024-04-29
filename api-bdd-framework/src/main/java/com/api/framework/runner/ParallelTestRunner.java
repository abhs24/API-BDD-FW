package com.api.framework.runner;

import org.testng.annotations.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.javaUtils.TestContext;
import org.testng.annotations.DataProvider;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;

public class ParallelTestRunner extends BaseRunner {

	private static final Logger logger = LoggerFactory.getLogger(ParallelTestRunner.class);

	@Override
	@DataProvider(parallel = true)
	public Object[][] scenarios() {
		Object[][] cucumberScenarios = null;
		try {
			cucumberScenarios = super.scenarios();
		} catch (Exception e) {
			logger.error("!!!!!!!!!!!!ERROR Please check feature file if there are any lexical errors!!!");
		}
		return cucumberScenarios;
	}
	

}
