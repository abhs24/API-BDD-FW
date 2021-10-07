# Generic API Framework
Generic API Framework is one stop solution for automation of REST & SOAP API's. We have used generic technology like Java, TestNG, Cucumber, Selenium etc. As all technologies are generic so we don’t have to spend time and money on the training while using it for any automation need. Anyone can just plug and use it directly.

# Features 
1)	Configure, add dependencies and ready for execution
2)	BDD based Framework
    1. Tag based scenarios 
    2. Tag based Execution
3)	Sequential and Parallel execution
4)	Selenium Grid Support
5)	Logger and Reports
    1.	Test Method Level- Using Extent Report
    2.	Framework Level -Using Log4j
6)	Database Support – Configure Database and use it (MySQL, Oracle, etc.)
7)	XML, JSON & SOAP Message Support
8)	All REST Methods supported (Microservice Testing)
9)	Parameterized test data, REST API Endpoint (URI)
10)	Lightening Fast API Automation [1000 TCs in ~ 4-5 mins]
11)	Test Data management facility at Run time, Global, Static, Test script Level
12) Support for REGEX and KEYWORDS
13)	Predefined Steps and Step Definitions
14)	QTest Integration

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

