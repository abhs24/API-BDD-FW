package com.allure.hooks;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;

public class AllureHooks {

	Scenario scn;

	@Before
	public void SetUpHooks(Scenario s) {
		this.scn = s;

	}
	
	@AfterStep
	public void afterStep() {
		/*
		 * if (scn.isFailed()) { File screenshot = ((TakesScreenshot)
		 * WebDriverFactory.getDriver()).getScreenshotAs(OutputType.FILE); try {
		 * Allure.attachment("Failed Case", FileUtils.openInputStream(screenshot)); }
		 * catch (IOException e) { // TODO Auto-generated catch block
		 * e.printStackTrace(); } }
		 */
		if (scn.isFailed()) {
			Allure.attachment("Failed", "Failed");
		}
	}
}

