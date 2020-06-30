Feature: Client Specific Feature
 
   @Test
  Scenario Outline: To verify is user is able to submit POST request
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
    Then the user verifies response value of node "//AuthResponse/status" as "PASS"
    #************Client Specific Steps added************************************************
    And the user adds client specific step definitions
    
    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat  | transactionAmount | cardNumber       | cardType |      contentType             |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML            | 1111              | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |             
    