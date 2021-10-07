# Generic REST & SOAP API BDD Framework
REST and SOAP API BDD Framework is a generic Framework for automation of Web Application API testing. We have used generic technology like Java, TestNG, Cucumber etc. As all technologies are generic so we don’t have to spend time and money on the training while using it too for any product. Anyone can just plug and use it directly.

# Features 
1)	Configure, add dependencies and ready for execution
2)	BDD based Framework
    1. Tag based scenarios 
    2. Tag based Execution
5)	Sequential and Parallel execution
6)	Selenium Grid Support
7)	Logger and Reports
    1.	Test Method Level- Using Extent Report
    2.	Framework Level -Using Log4j
8)	Database Support – Configure Database and use it (MySQL, Oracle, etc.)
9)	XML, JSON & SOAP Message Support
10)	All REST Methods supported (Microservice Testing)
11)	Parameterized test data, REST API Endpoint (URI)
12)	Lightening Fast API Automation [1000 TCs in ~ 4-5 mins]
13)	Test Data management facility at Run time, Global, Static, Test script Level
14) Support for REGEX and KEYWORDS
15)	Predefined Steps and Step Definitions
16)	QTest Integration

# How to Use
1)	Create Simple maven project in Eclipse
2)	Add JFrog Framework Dependency and Maven Surefire Plugin Information to the POM File
3)	JFrog Set Up Guide - https://github.globalpay.com/test-enablement/documentation/blob/master/cloud%20artifactory/set-up-cloud-artifactory-to-pull-artifacts.md
4)	Create Feature Files at desired path ex. src/test/resources/feature
5)	Create testng.xml at desired path ex. src/test/resources
6)	Mention the glu code folder path given in the template (src/test/resources)
7)	Create test-suite-config.properties and run-config.properties at path src/test/resources/properties/framework
8)	Create xx-env-config.properties at path src/test/resources/properties/user-defined/ where ‘xx’ is the environment.name (ex. qa, dev, cert, staging, prod) which we define in test-suite-config.properties
      
`Please refer Sample Project from git repository for more details - https://github.globalpay.com/test-enablement/api-bdd-framework/tree/master/sample-projects/sample-client-automation-suite`

