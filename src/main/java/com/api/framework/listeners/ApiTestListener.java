package com.api.framework.listeners;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import com.api.framework.httpUtils.RestHttpHandlerObjectFactory;
import com.api.framework.message.processor.MessageProcessorFactory;
import com.api.framework.reporting.ExtentLogger;

public class ApiTestListener implements IInvokedMethodListener {

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * org.testng.IInvokedMethodListener#beforeInvocation(org.testng.IInvokedMethod,
	 * org.testng.ITestResult)
	 */
	@Override
	public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {

		MessageProcessorFactory.createInstance();
		RestHttpHandlerObjectFactory.createInstance();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * org.testng.IInvokedMethodListener#afterInvocation(org.testng.IInvokedMethod,
	 * org.testng.ITestResult)
	 */
	@Override
	public void afterInvocation(IInvokedMethod method, ITestResult testResult) {

		MessageProcessorFactory.endIMessageProcessorInstance();
		RestHttpHandlerObjectFactory.endInstance();

		if (method.isTestMethod()) {
			if (testResult.isSuccess() == true)
				ExtentLogger.pass("<font size='3' color='LimeGreen'> <b> Test Case Passed </b></font></color>");
			else {
				ExtentLogger.fail(testResult.getThrowable());
				// assignExceptionCategory(testResult.getThrowable());
			}
		}
	}

	/*
	 * private void assignExceptionCategory(Throwable t) {
	 * switch(t.getClass().toString().replace("class", "").replace(" ", "")) {
	 * 
	 * case "java.lang.AssertionError":
	 * 
	 * if(ExtentManager.getDefectId().equals("NoDefectID")){
	 * ExtentLogger.assignCategory("***Application-New-Defect***"); ExtentLogger.
	 * info("<font size='3' color='Red'> Test Case Failed due to applicaiton error. Please verify the assertions and raise a defect.</font></color>"
	 * ); } else{ ExtentLogger.assignCategory("***Application-Known-Defect***");
	 * ExtentLogger.
	 * info("<font size='3' color='Red'> Test Case Failed due to known applicaiton defect. Please refer defect : "
	 * + ExtentManager.getDefectId() +"</font></color>"); ExtentLogger.
	 * info("<a href=\"td://transit.tsys_acquiring.wqw2tsysapp10.qa.tas.corp:8080/qcbin/DefectsModule-000000004243046514?EntityType=IBug&EntityID="
	 * +ExtentManager.getDefectId()+"\">QC Defect Link - "+ExtentManager.getDefectId
	 * ()+"</a>" ); }
	 * 
	 * break;
	 * 
	 * case "java.lang.NullPointerException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'>Test Case Failed due to script/environmental issue!!!</font></color>"
	 * ); ExtentLogger.assignCategory("***Script-Issue***"); break;
	 * 
	 * case "org.dom4j.InvalidXPathException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'> Test case failed due to Xpath related issue !!!</font></color>"
	 * ); break;
	 * 
	 * case "org.dom4j.DocumentException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'> Test case failed due to XML Req/Res related issue !!!</font></color>"
	 * ); break;
	 * 
	 * case "java.lang.IllegalArgumentException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); break;
	 * 
	 * case "org.testng.TestNGException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'> Test case failed due to TestNG related issue !!!</font></color>"
	 * ); break;
	 * 
	 * case "org.testng.SkipException":
	 * ExtentLogger.assignCategory("***Script-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'> Test case skipped as there are undefined steps in feature file !!!</font></color>"
	 * ); break;
	 * 
	 * default: ExtentLogger.assignCategory("***Unknown-Issue***"); ExtentLogger.
	 * info("<font size='3' color='Orange'> Test case failed as there is an unknown issue !!!</font></color>"
	 * ); break;
	 * 
	 * } }
	 */
}
