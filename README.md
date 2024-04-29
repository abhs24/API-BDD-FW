
![](images/test-enablement-logo.png)

# **Generic API Framework (GAF)**
> _Generic API Framework is one stop solution for automation of REST & SOAP API's. As we have used generic technologies like Java, TestNG, Cucumber and Selenium, we don’t have to spend time and money on training the team members to use this solution for API automation_ 

---

## **Table of Contents**
- [**Features of GAF**](#features-of-gaf)
- [**Getting Started with GAF**](#getting-started-with-gaf)
- [**Keep Yourself up to date with GAF**](#keep-yourself-up-to-date-with-gaf)
- [**Pluggable Utilities**](#pluggable-utilities)
- [**Help and Feedback**](#help-and-feedback)
---


## **Features of GAF**
1)	**Plug** (*add dependencies*), **Configure** (*add some configurations*) and **Play** (*ready for execution*)
2)	A *collaborative* **BDD** based framework which supports
	- Tag based Scenarios
    - Tag based Execution
3)	Inbuilt *Sequential* and *Parallel* Execution Support
5)	Intuitive Logging and Reporting
    - Test Case or Test Method Level - Using *Extent Report*
    - Framework Level - Using *Log4j*
	
6)	Inbuilt **DataBase Support** - Just Configure & Use
7)	Supports commonly used Message Formats - **XML, JSON & SOAP** 
8)	Supports **Microservice Testing** (*All REST Methods - GET, POST, PUT, DELETE, PATCH.. etc*)
1) Easy Test Data Management - *Static, Dyanmic, Global & Local (Test Script Level)*
10)	Supports **Dynamic Parameterization** of *Test Data*, *API Endpoint (URI)* & *many more..*
11)	Facilitates *Lightening Fast API Automation* [1000 TCs in ~ 4-5 mins]
12) Support for **REGEX** generation and validation at run time
13) Predefined framework level **KEYWORDS** such as SYSDATE, RANDOM_NUMBER for passing/validating API request/response parameters
14)	***Predefined Steps and Step Definitions*** for almost all *API Operations* including *Request Pre-Processing, Sending Request to server, Response Post-Processing*

15)	Inbuilt **QTest Integration**
16)	Inbuilt **Rally Integration**

[Back To The Top](#table-of-contents)

---

## **Getting Started with GAF**

- Create Simple Archetype Maven Project in Eclipse
- Add 'Framework Dependency' and 'Maven Surefire Plugin' Information to the POM File as below -

	>  For more information on 'How to pull artifacts/dependencies from **JFrog Cloud Artifactory**' (like maven central) directly, refer the guidelines [here...](https://github.globalpay.com/test-enablement/documentation/blob/master/cloud%20artifactory/set-up-cloud-artifactory-to-pull-artifacts.md)

	```xml
	<dependency>
		<groupId>com.openframework.tsys</groupId>
		<artifactId>api-bdd-framework</artifactId>
		<version>8.0.0</version>
	</dependency>
	```

	```xml
	<plugins>
		<!-- Following plugin executes the testng tests -->
		<plugin>
			<groupId>org.apache.maven.plugins</groupId>
			<artifactId>maven-surefire-plugin</artifactId>
			<version>2.15</version>
			<configuration>
			<!-- Suite testng xml file to consider for test execution -->
				<suiteXmlFiles>
					<suiteXmlFile>src/test/resources/testng.xml</suiteXmlFile>
					</suiteXmlFiles>
			</configuration>
		</plugin>
	</plugins>		
	```

 - Create **Feature Files & Step Definitions**
 	- Create features file/s at path ```src/test/resources/features``` and give them name ex. ```client.feature```
	- Write the tests in ```BDD style``` i.e. using ```Given, When, Then, And```  keywoards. 
	
		Example -

		```xml
		@SampleTest
		Scenario Outline: To verify if the payload is empty
		Given Test Case id is "TC_ID_<SrNo>"
		When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
		And the user sets the request header parameter "content-type" as "<contentType>"
		And the user sends the "POST" request to base URI

		Examples: 
		| SrNo | MessageFormat |  contentType                  | payloadFile    |
		| 11   | JSON          |  application/json             | EmptyPayload   |  
		| 12   | XML           |  text/xml; charset=iso-8859-1 | EmptyXMLPayload|   
		```

	- Use ```Predefined``` BDD Steps & [Step Definitions](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/api-bdd-framework/src/main/java/com/api/framework/test/stepDefs/RestApiStepDefinitions.java) in framework. You can also add custom steps and step definitions as per your project need at ```src/test/java``` 
	
		*Example* - ```ClientStepDefinitions.java``` is created in sample project at ```src/test/java``` inside package ```com.client.test.stepDefs```

	
		> Refer sample project for more details here >> <https://github.globalpay.com/test-enablement/api-bdd-framework/tree/master/sample-projects/sample-client-automation-suite>
	
 - Create following ***Property Files*** at path ```src/test/resources/properties/framework```
	- **```test-suite-config.properties```**
	
		This file has properties which are ```mandatory``` for framework to execute your tests. The properties includes ```environment name```, ```request template path```, ```test suite name```, ```QTest integration flag``` and **MOST IMPORTANT** ```additional property files path``` i.e. property files other than ```test-suite-config.properties``` and ```run-config.properties``` which needs to be loaded for use in tests. 
		
		>	Refer sample ```test-suite-config.properties``` file [here..](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/properties/framework/test-suite-config.properties)
		```properties
		additional.property.files.path = additional-config.properties;dev-env-config.properties;qtest-configuration.properties;
		```
		> **Note** - If the property file to be loaded resides in ```src/test/resources/properties/user-defined``` folder, only mention the filename ex. ```qtest-configuration.properties``` **ELSE**
		 mention the relative path of that file eg. ```src/test/resources/myProperties/SampleProp.properties``` 
	- **```run-config.properties```** 
		
		This file contains the additional tags to be executed property. These tags are the ones  which we mention in-addition to the tags provided in ```testng.xml``` file. These tags will get logically ```'OR'ed``` with that of in ```testng.xml```. One can also provide all tags to be executed here such that this file act as single source of truth for controlling your test execution. 
		>	Refer sample ```run-config.properties``` file [here..](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/properties/framework/run-config.properties)
		```properties
		additional.tags.to.execute = @Test or @Regression
		```
 - Create following ***Property Files*** at path ```src/test/resources/properties/user-defined```
	- **```xx-env-config.properties```** 
	
		- Create ```xx-env-config.properties``` at path ```src/test/resources/properties/user-defined/``` where ```xx``` is the ```environment.name``` property value defined in ```test-suite-config.properties``` (ex. qa, dev, cert, staging, prod)
		- This file contains details specific to the environment such as ```application.base.url``` or ```application.endpoint.uri``` and database connectivity related configurations such as ```dbusername```, ```dbpasssword``` and so on. 
		
			>	Refer sample ```xx-environment-config.properties``` file [here](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/properties/user-defined/qa-env-config.properties)
		- Multiple environment config file can exists at a time ex. ```dev-env-config.properties``` or ```qa-env-config.properties``` however only one will be effective and picked up at runtime based on the ```environment.name``` property value defined in ```test-suite-config.properties```

	- **```additional-config.properties```**
		- Creation of this file is ***OPTIONAL***. In place of this file, one can create any file (as-per-need) however we need to mention the name of this file in ```additional.property.files.path``` property of ```test-suite-config.properties``` file
		- This file can contains additional properties which one need to define and use for our tests. 	
		
			> Refer sample ```additional-config.properties``` file [here..](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/properties/user-defined/additional-config.properties)
	- **```qtest-configuration.properties```**
		- This file will need to be created when you want to use ```qTest integration``` capability of this framework
		- It includes qTest related properties such as ```token, qTest Server URL, Project ID, Module Id etc..``` 


			> Refer Sample ```qtest-configuration.properties``` file [here..](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/properties/user-defined/qtest-configuration.properties)

- Adding ***request-templates*** 
	- Create request-templates at path ```src/test/resources/request-templates/``` for your ```POST``` or ```PUT``` or ```PATCH``` request. 
	- These request-templates will serve as ```Payload``` for your API request and hence optional for ```GET``` requests. 
	- Path to your request-template is ***customizable*** and can be defined in property ```application.request.template.path``` of ```test-suite-config.properties``` file. Currently, the path is set to ```src/test/resources/request-templates/``` hence we have added our request templates to this path. 

		> Refer to sample ```JSON```, ```XML```, ```SOAP``` request templates [here..](https://github.globalpay.com/test-enablement/api-bdd-framework/tree/master/sample-projects/sample-client-automation-suite/src/test/resources/request-templates)
	

- Create ```testng.xml``` at path ```src/test/resources``` and add following details to it. 
  
  	> Refer to sample ```testng.xml file``` [here...](https://github.globalpay.com/test-enablement/api-bdd-framework/blob/master/sample-projects/sample-client-automation-suite/src/test/resources/testng.xml)
	- Name the test suite as below
		```xml
		<suite name="my-api-test-suite">
		```
 	- Mention ```featureFilePath``` and the ```glueCodePackageName```
 		>**Note** - 
	  	> If there are ```multiple feature files``` to run, mention path to ```parent``` folder containing the feature files.
	  	> If there are ```multiple glue code package names```, mention them all seperated by ```comma```

		```xml
		<parameter name="featureFilePath" value="src/test/resources/feature/"/>
    	<parameter name="featureFilePath" value="src/test/resources/feature/Login.feature"/>
		```
		```xml
		<parameter name="glueCodePackageName" value="com.api.framework.test.stepDefs,com.client.test.stepDefs"/>
		```

 	- Mention ```tagsToExecute``` ex. @SampleTest. 
		> **Note** - Mulitiple tags can be provided by using keywords ```or``` OR ```and``` which eventually will apply ```logical or``` / ```logical and```  condition to the tags to be executed
		 ```xml
		 <parameter name="tagsToExecute" value="@SampleTest"/>
		 ```
	- Mention the *Runner Class* - **Sequential or Parallel**
		```xml
		<test name="Test">
			<!--    For Parallel Execution -->
    		<classes>
    		  	<class name="com.api.framework.runner.ParallelTestRunner" />
    		</classes>
		</test>

		or

		<test name="Test">
			<!--    For Sequencial Execution -->
    		<classes>
    		  	<class name="com.api.framework.runner.SequentialTestRunner" />
    		</classes>
		</test>
		```
	- Mention the [Parallel TestNG attribute](https://testng.org/doc/documentation-main.html#parallel-running) name ex. ```methods, tests, classes, instance``` as per your need and parallel ```thread-count``` if you opt for *Parallel Test Runner*
		```xml
		<suite name="my-api-test-suite" parallel="methods" data-provider-thread-count="50">
		```

- That's It ! You are all good to build your tests and execute it now
- We can execute these tests either via ```testng.xml``` or ```POM.xml``` files as per our project implementation.
    
[Back To The Top](#table-of-contents)

---

## **Pluggable Utilities**
> Test Enablement Team have developed set of 'Standalone Utilities' that can be plugged into GAF or **any other** automation framework to enhance the automation capabilities and enrich the automation experience. Below are the details of these utilities -

	
- **QTest Intergation for Test Management**

	qTest is a test management tool used for Project Management, Bug Tracking, and Test Management. This feature is natively integrated into GSF which allows the Test results to be updated into QTest directly once Test Scripts execution is completed. 
	
	> Below are some configurations that we need to do in our client side automation framework in order to utilise qTest methods and capabilities.

	- Set flag ```qTest.integration.required=yes``` in ```test-suite-config.properties``` file at path ```src/test/resources/properties/framework```. Set this flag ```qTest.integration.required=no``` if you do not want to use it for any Test runs
	- To use ```qTest integration``` capability of this GAF framework you need to create ```qtest-configuration.properties``` file at path ```src/test/resources/properties/user-defined/```. 
  	This ```qtest-configuration.properties``` file includes qTest related properties such as ```token, qTest Server URL, Project ID, Module Id etc..``` which are required to map the automation test with qTest test cases.
	- There is one pre-defined feature step & corresponding step definition prepared for qtest integration which you can use in your project to facilitate this mapping.

		```
		Feature Step : User execute testcases Id "TC-XX" and module 'TestCases->Subject->CMF->2019 Test Cases->19.4.1 test cases->Defects'
		```

		> Refer Sample ```qtest-configuration.properties``` file [here..](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/test/resources/properties/user-defined/qTestConfiguration.properties)

		> Refer Sample qTest [feature step](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/test/resources/feature/Login.feature) and [step definition](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/main/java/com/orangehrm/pages/web/LoginPage.java) for more details

		> Refer 'step-by-step' guide for integration of this library with 'Generic-Selenium-Framework' or 'Any other automation framework [here..](https://github.globalpay.com/test-enablement/qtest-integration-utility/blob/master/README.md)
    
- **Rally Intergation for Test/Project Management**

	Rally is a test management tool used for Project and Test Management. GAF has inbuilt integration of Rally which allows the Test results to be updated into Rally directly once Test Scripts execution is completed. 
	
	> Below are some configurations that we need to do in our client side automation framework in order to utilise Rally methods and capabilities.

	- Set flag ```rally.integration.required=yes``` in ```test-suite-config.properties``` file at path ```src/test/resources/properties/framework```. Set this flag ```rally.integration.required=no``` if you do not want to use it for any Test runs
	- To use ```rally integration``` capability of this GSF framework you need to create ```rally-configuration.properties``` file at path ```src/test/resources/properties/user-defined/```. 
  	This ```rally-configuration.properties``` file includes rally related properties such as ```Rally token, Rally Server URL, Rally Application Name, Build Number etc..``` which are required to map the automation test with test cases in Rally.
	- There is one pre-defined feature step & corresponding step definition prepared for this integration which you need to use in your project to facilitate this mapping.

		```
		Feature Step : User execute testcases Id "TC323180" and testSet 'TS999'
		```

		> Refer Sample ```rally-configuration.properties``` file [here..](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/test/resources/properties/user-defined/rally-configuration.properties)

		> Refer scenario ```@RallyTest``` implemented in sample orange-hrm project [feature step](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/test/resources/feature/Login.feature) and [step definition](https://github.globalpay.com/test-enablement/generic-selenium-framework/blob/master/orange-hrm/src/main/java/com/orangehrm/pages/web/LoginPage.java) for more details

		> Refer 'step-by-step' guide for integration of this library with 'Generic-Selenium-Framework' or 'Any other automation framework [here..](https://github.globalpay.com/test-enablement/rally-integration-utility/blob/master/README.md)

[Back To The Top](#table-of-contents)	

## **Keep Yourself up to date with GAF**

- We are continuously enhancing the capabilities of GAF. Refer to the [Release Notes](https://docs.google.com/document/d/1M6Uf5kHwy6VBFEl1QBwEuYlfT_PoSyAYE0c5q0c9nPQ/edit?usp=sharing) to get more information on '**Recent Feature Enhancements & Defect Fixes**' in GAF that we keep adding time to time
- Refer following links for demo video recordings
	- [Getting Started with GAF](https://drive.google.com/file/d/1OSnyTXCbZx8WmVJA6ClR3uO46-uIxt52/view?usp=sharing)
	- [Recent Enhancements Walkthrough](https://drive.google.com/file/d/1djCeO9AamPXbhynYgfHIDENABMpdZHvE/view?usp=sharing)
	- [SOAP Message Handling Capability Usage](https://drive.google.com/file/d/19kIWTv7mPAPds-g4cEYU1DdzyyBWGryO/view?usp=sharing)
	- [Environment Property Enhancements](https://drive.google.com/file/d/1hRlzTHmpYkKvpsbtWR3V3T7f9yG3zUIZ/view?usp=sharing)
	- [Database Capability Usage](https://drive.google.com/file/d/1KxgUO9C-DpXIuKcuNDCnwaGzBn0onj0Q/view?usp=sharing)



[Back To The Top](#table-of-contents)

---


## **Help and Feedback**
- Please write to us at <TestAutomation@globalpay.com> if you need any clarification or have queries on any of the above
- We welcome your feedback. Feel free to file issues and/or enhancement requests using [this form](https://forms.gle/Zk4qZhJGisBxdaqf6)
- Please join us on the [Test Engineering And DevOps](https://chat.google.com/room/AAAAc-H68DM) Google Chat Group to discuss all things related to this framework and many more frameworks.
- Follow us on  [TeamGP Community](https://team.globalpay.com/teamGP/ls/community/test-enablement-te-community/dashboard) to keep a tab on all updates from Test Enablement Team.

[Back To The Top](#table-of-contents)