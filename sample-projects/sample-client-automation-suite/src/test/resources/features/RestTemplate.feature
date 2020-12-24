Feature: REST API Template

	@High
  @REST_API_GET_OPTIONS_HEAD_TRACE
  Scenario Outline: To verify if the user is able to send <restHttpMethod> REST service
    Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "<restHttpMethod>" request to endpoint URI "<endpoint>"
    Then the user verifies status code as "<statusCode>"

    Examples: 
      | SrNo | serviceName | restHttpMethod | endpoint            | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | GET            | /getAllCustomerList | JSON          | Mozilla/5.0 | application/json | 200        |
      | 2    | customer    | OPTIONS        | /getAllCustomerList | JSON          | Mozilla/5.0 | application/json | 200        |
    
  #*************************************************************************************************************************************
  @SanityTest
  @REST_API_POST_DELETE
  Scenario Outline: To verify if the is able to send POST request and then send DELETE request with parameter from POST response
    Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "CreateCustomerRequest"
    And the user sets the value of request node "//customerCode" as "<<<RANDOM_NUMBER_6>>>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to endpoint URI "/createCustomer"
    And the user stores response node "//customerCode" value in property "RES_customerCode"
    Then the user verifies status code as "<statusCode>"
    And the user verifies response value of node "//customerCode" as "REQ-RANDOM_customerCode"
    #------------------------------------------------------------------------------------------------------------------------
    When the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "DELETE" request to endpoint URI "/deleteCustomer/<<<RES_customerCode>>>"
    Then the user verifies status code as "<statusCode>"

    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | JSON          | Mozilla/5.0 | application/json | 200        |

  #*************************************************************************************************************************************
  	@High
  @REST_API_POST_GET
  Scenario Outline: To verify if the is able to send POST request and then send GET request with parameter from POST response
    Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "CreateCustomerRequest"
    And the user sets the value of request node "$.customerCode" as "<<<RANDOM_NUMBER_6>>>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to endpoint URI "/createCustomer"
    And the user stores response node "$.customerCode" value in property "prop_customerCode"
    Then the user verifies status code as "<statusCode>"
    And the user verifies response value of node "$.customerCode" as "prop_customerCode"
    #------------------------------------------------------------------------------------------------------------------------
    When the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "GET" request to endpoint URI "/getCustomerDetails/<<<prop_customerCode>>>"
    Then the user verifies status code as "<statusCode>"
    And the user verifies response value of node "$.customerCode" as "prop_customerCode"

    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | JSON          | Mozilla/5.0 | application/json | 200        |

  #*************************************************************************************************************************************
  @REST_API_POST_PUT
  Scenario Outline: To verify if the is able to send POST request and then send PUT request with parameter from POST response
    Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "CreateCustomerRequest"
    And the user sets the request header parameter "content-type" as "<contentType>"
    # New Implementation
    And the user generates "<<<RANDOM_NUMBER_6>>>" and save in property "myRandomNumber" at test case level
    And the user sets the value of request node "//customerID" as "myRandomNumber"
    #And the user sets the value of request node "//customerID" as "<<<RANDOM_NUMBER_6>>>"
    And the user sends the "POST" request to endpoint URI "/createCustomer"
    And the user stores response node "//customerCode" value in property "myResponse"
    Then the user verifies status code as "<statusCode>"
    And the user verifies response value of node "//customerCode" as "myResponse"
    And the user verifies response value of node "//customerID" as "myRandomNumber"
    #------------------------------------------------------------------------------------------------------------------------
    # Legacy Implementation
    And the user sets the value of request node "//customerCode" as "<<<RANDOM_NUMBER_6>>>"
    And the user sends the "POST" request to endpoint URI "/createCustomer"
    And the user stores response node "//customerCode" value in property "RES_customerCode"
    Then the user verifies status code as "<statusCode>"
    And the user verifies response value of node "//customerCode" as "REQ-RANDOM_customerCode"
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "UpdateCustomerRequest"
    And the user sets the value of request node "//firstName" as "ABC"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "PUT" request to endpoint URI "/updateCustomer/<<<RES_customerCode>>>"
    Then the user verifies status code as "<statusCode>"

    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | JSON          | Mozilla/5.0 | application/json | 200        |