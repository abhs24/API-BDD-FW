Feature: Test Template

  @TEST
  Scenario Outline: To verify is user is able to submit POST request with <MessageFormat> message for cardType <cardType> successfully
    Given Test Case id is "TC_ID_<SrNo>"
    # ************* This step can be used if we want to use Qtest Integration ************************
    Given user execute testcase Id "TC-16" and module 'TestCases->Subject->CMF->2019 Test Cases->19.6.1 test cases->Defects'
    
    ####################################### Test Case Step 1 #########################################
    
    #******************Fetching a template of Format XML/JSON******************************************
    When the user gets "<MessageFormat>" request template having name as "TestCaseTemplate"
    
    #**********Generating Values and Save in Test Case Level property Using Predefined Keywords *****
    And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "randomNumber" at test case level
    And the user generates "<<<SYSDATE>>>" and save in property "todaysSystemDate" at test case level
   	And the user generates "<<<SYSDATE+1>>>" and save in property "tomorrowsSystemDate" at test case level
   	And the user generates "<<<SYSDATE-2>>>" and save in property "yesterdaysSystemDate" at test case level
   	And the user generates "<<<SYSDATE_MM-dd-yy>>>" and save in property "systemDateFormat" at test case level
   	And the user generates "<<<SYSDATE_yyyy-MM-dd>>>" and save in property "systemDateFormat2" at test case level
   	And the user generates "<<<REGEX_[a-zA-z0-9]{5}>>>" and save in property "customerCode" at test case level
   	
   	#**********Generating Values and Save in Test Suite Level property using Predefined Keywords *****
   	And the user generates "ExtRef12<<<RANDOM_NUMBER_6>>>" and save in property "externalReferenceID" at test suite level
   	And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "globalString" at test suite level
    
    #******************Updating request node values from Examples**************************************
    And the user sets the value of request node "//Auth/deviceID" as "<deviceID>"
    And the user sets the value of request node "//Auth/transactionKey" as "<transactionKey>"
    
    #******************Updating request node values with hardcoded values******************************
    And the user sets the value of request node "//Auth/cardDataSource" as "MANUAL"
    
    #*****************Updating the request node values with random generated unique value*****************
    And the user sets the value of request node "//Auth/transactionAmount" as "randomNumber"
    And the user sets the value of request node "//Auth/externalReferenceID" as "ExtRef12<<<RANDOM_NUMBER_6>>>"
    
    #*****************Multiple Iterations using Examples*************************************************
    And the user sets the value of request node "//Auth/cardNumber" as "<cardNumber>"
    
    #******************Setting request header************************************************************
    And the user sets the request header parameter "content-type" as "<contentType>"
    
    #******************Modifying the Request Template Runtime********************************************
   	And the user creates preceding-sibling with name 'preNode' to request node having path "//Auth/transactionAmount"
   	And the user sets the value of request node "//Auth/preNode" as "randomNumber"
   	And the user creates following-sibling with name "postNode" to request node having path "xpath.xml.key"
   	And the user sets the value of request node '//Auth/postNode' as 'sampleRegex'
   	And the user creates child with name "childNode" to request node having path "//Auth/externalReferenceID"
   	And the user sets the value of request node "//Auth/externalReferenceID/childNode" as "<<<REGEX_[a-zA-z0-9]{5}>>>"
    And the user add mutiple child nodes "sample.xml.child" to request node having path "//Auth/externalReferenceID"
    And the user verifies the presence of request node having path "//Auth/preNode"
    
    ############  Sending Request to Server #########
    And the user sends the "POST" request to base URI
    
    #************** Dynamic Endpoint Paramterization ********************
    And the user sends the "GET" request to endpoint URI "/getCustomerDetails/<<<customerCode>>>"
    
    ############  Response PostProcessing ###########
    
    #*******************Storing Response value in user defined property**********************************
    And the user stores response node "//AuthResponse/transactionID" value in property "My_Custom_transactionID"
    And the user stores response node "//Auth/developerID" value in property "myDeveloperId"
    
    #*******************Verifying Response Code ***************************************
    Then the user verifies status code as "<statusCode>"
    
    #*******************Verifying Response node value for assertion***************************************
    Then the user verifies response value of node "//AuthResponse/status" as "PASS"
    Then the user verifies response value of node "//Auth/externalReferenceID/childNode" matches regex "[a-zA-z0-9]{5}"
    And the user verifies response value of node "//Auth/preNode" as "randomNumber"
    Then the user verifies response value of node "//Auth/developerID" as "myDeveloperId"
    And the user verifies response value of node "//Auth/developerID" as "<<<CONTAINS_01>>>"
    And the user verifies the presence of response node having path "//Auth/externalReferenceID/childNode"
    
    
    ############################## Test Case Step 2 -Dependent on previous Step1 ######################################################
    
    When the user gets "<MessageFormat>" request template having name as "DependentTestCaseTemplate"
    And the user sets the value of request node "//SearchTransaction/deviceID" as "<deviceID>"
    And the user sets the value of request node "//SearchTransaction/transactionKey" as "<transactionKey>"
    
    #********************Making use of Response value stored in previous steps****************************
    And the user sets the value of request node "//SearchTransaction/transactionID" as "My_Custom_transactionID"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//SearchTransactionResponse/status" as "PASS"
    
    #*********************Verifying the response values stored in previous step in response of current step
    And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/transactionID" as "My_Custom_transactionID"
      
    #*********************Verifying the random generated values in previous step in response of current step
    And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/externalReferenceID" as "externalReferenceID"

    #*********************Verifying cardType given in Examples for respective card transaction in response
    #And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/cardType" as "<cardType>"

    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat  | transactionAmount | cardNumber       | cardType |      contentType             |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 1111              | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |             
      | 2    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 2222              | 5111111111111111 | M        | text/xml; charset=iso-8859-1 |             
      | 3    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 3333              | 456666666666666  | X        | text/xml; charset=iso-8859-1 |             
      | 4    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 4444              | 6089777777777777 | R        | text/xml; charset=iso-8859-1 |             
      | 5    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 5555              | 546533333333333	 | R        | text/xml; charset=iso-8859-1 |             
      | 6    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 6666              | 3564333333333333 | J        | text/xml; charset=iso-8859-1 |             
  
  
  
 @High
  Scenario Outline: To verify is user is able to submit POST request with <MessageFormat> message for cardType <cardType> successfully
    Given Test Case id is "TC_ID_<SrNo>"
   When the user gets "<MessageFormat>" request template having name as "TestCaseTemplate"
    And the user sets the value of request node "//Auth/deviceID" as "<deviceID>"
    And the user sets the value of request node "//Auth/transactionKey" as "<transactionKey>"
    And the user sets the value of request node "//Auth/cardDataSource" as "MANUAL"
    And the user sets the value of request node "//Auth/transactionAmount" as "<<<RANDOM_NUMBER_3>>>"
    And the user sets the value of request node "//Auth/cardNumber" as "<cardNumber>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    And the user stores response node "//AuthResponse/transactionID" value in property "RES_transactionID_<SrNo>"
    Then the user verifies response value of node "//AuthResponse/status" as "FAIL"
    
    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat  | transactionAmount | cardNumber       | cardType |      contentType             |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 1111              | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |             
   
   
   @SanityTest @High
  Scenario Outline: To verify is user is able to submit POST request with <MessageFormat> message for cardType <cardType> successfully
    Given Test Case id is "TC_ID_<SrNo>"
   When the user gets "<MessageFormat>" request template having name as "TestCaseTemplat"
    And the user sets the value of request node "//Auth/deviceID" as "<deviceID>"
    And the user sets the value of request node "//Auth/transactionKey" as "<transactionKey>"
    And the user sets the value of request node "//Auth/cardDataSource" as "MANUAL"
    And the user sets the value of request node "//Auth/transactionAmount" as "<<<RANDOM_NUMBER_3>>>"
    And the user sets the value of request node "//Auth/cardNumber" as "<cardNumber>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    And the user stores response node "//AuthResponse/transactionID" value in property "RES_transactionID_<SrNo>"
    Then the user verifies response value of node "//AuthResponse/status" as "PASS"
    
    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat  | transactionAmount | cardNumber       | cardType |      contentType             |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 1111              | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |             
    