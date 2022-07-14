package com.api.framework.runner;

import org.testng.annotations.Test;
import com.api.framework.runner.BaseRunner;
import com.api.framework.common.TestExecutionDataHolder;
import com.api.framework.javaUtils.TestContext;
import com.api.framework.reporting.ExtentReportTestFactory;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;

public class SequentialTestRunner extends BaseRunner {

	@Test(groups = "cucumber", description = "Runs Cucumber Feature", dataProvider = "cucumber-examples-parallel")
	public void runScenarios(PickleWrapper pickleWrapper, FeatureWrapper featureWrapper) throws Throwable {
		ExtentReportTestFactory.createNewTest(featureWrapper.toString(), pickleWrapper.toString());
		ExtentReportTestFactory.assignTestCategories(pickleWrapper.getPickle().getTags());
		TestExecutionDataHolder.getTestResultMap().put("SCENARIO_NAME", pickleWrapper.getPickle().getName());
		cucumberRunner.runScenario(pickleWrapper.getPickle());
		TestContext.getSoftAssert().assertAll();
	}

}
