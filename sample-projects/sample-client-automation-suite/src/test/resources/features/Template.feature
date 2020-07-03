Feature: Test Template

  @TEST
  Scenario Outline: To verify is user is able to submit POST request with <MessageFormat> message for cardType <cardType> successfully
    Given Test Case id is "TC_ID_<SrNo>"
    ####################################### Test Case Step 1 #########################################
    
    #******************Fetching a template of Format XML/JSON******************************************
    When the user gets "<MessageFormat>" request template having name as "TestCaseTemplate"
    
    #******************Updating request node values from Examples**************************************
    And the user sets the value of request node "//Auth/deviceID" as "<deviceID>"
    And the user sets the value of request node "//Auth/transactionKey" as "<transactionKey>"
    
    #******************Updating request node values with hardcoded values******************************
    And the user sets the value of request node "//Auth/cardDataSource" as "MANUAL"
    
    #*****************Updating the request node values with random generated unique value*****************
    And the user sets the value of request node "//Auth/transactionAmount" as "<<<RANDOM_NUMBER_3>>>"
    And the user sets the value of request node "//Auth/externalReferenceID" as "ExtRef12<<<RANDOM_NUMBER_6>>>"
    
    #*****************Multiple Iterations using Examples*************************************************
    And the user sets the value of request node "//Auth/cardNumber" as "<cardNumber>"
    
    #******************Setting request header************************************************************
    And the user sets the request header parameter "content-type" as "<contentType>"
    
    #*******************Sending Request to Server******************************************************
    And the user sends the "POST" request to base URI
    
    #*******************Storing Response value in user defined property**********************************
    And the user stores response node "//AuthResponse/transactionID" value in property "RES_transactionID_<SrNo>"
    
    #*******************Verifying Response node value for assertion***************************************
    Then the user verifies response value of node "//AuthResponse/status" as "PASS"
    
    
    ############################## Test Case Step 2 -Dependent on previous Step1 ######################################################
    
    When the user gets "<MessageFormat>" request template having name as "DependentTestCaseTemplate"
    And the user sets the value of request node "//SearchTransaction/deviceID" as "<deviceID>"
    And the user sets the value of request node "//SearchTransaction/transactionKey" as "<transactionKey>"
    
    #********************Making use of Response value stored in previous steps****************************
    And the user sets the value of request node "//SearchTransaction/transactionID" as "RES_transactionID_<SrNo>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//SearchTransactionResponse/status" as "PASS"
    
    #*********************Verifying the response values stored in previous step in response of current step
    And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/transactionID" as "RES_transactionID_<SrNo>"
      
    #*********************Verifying the random generated values in previous step in response of current step
    And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/externalReferenceID" as "REQ-RANDOM_externalReferenceID"

    #*********************Verifying cardType given in Examples for respective card transaction in response
    #And the user verifies response value of node "//SearchTransactionResponse/transactionDetails/cardType" as "<cardType>"

    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat  | transactionAmount | cardNumber       | cardType |      contentType             |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 1111              | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |             
      | 2    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 2222              | 5499740000000057 | M        | text/xml; charset=iso-8859-1 |             
      | 3    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 3333              | 371449635392376  | X        | text/xml; charset=iso-8859-1 |             
      | 4    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 4444              | 6011000991001201 | R        | text/xml; charset=iso-8859-1 |             
      | 5    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 5555              | 38555565010005	 | R        | text/xml; charset=iso-8859-1 |             
      | 6    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON           | 6666              | 3530142019955809 | J        | text/xml; charset=iso-8859-1 |             
  
  
  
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
    