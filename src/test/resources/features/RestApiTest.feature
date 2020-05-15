Feature: REST API Automation

  @REST_API_TEST
  Scenario Outline: To verify if the user is able to send <restHttpMethod> REST service
   	Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "<MessageFormat>" request template having name as "CreateCustomerRequest"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to endpoint URI "<endpoint>"
    Then the user verifies status code as "200"

    Examples: 
      | SrNo | serviceName | restHttpMethod | endpoint               | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | POST           | /createCustomer        | JSON          | Mozilla/5.0 | application/json | 200        |
      | 2    | customer    | GET            | /getAllCustomerList    | JSON          | Mozilla/5.0 | application/json | 200        |
      | 3    | customer    | PUT            | /updateCustomer/666666 | JSON          | Mozilla/5.0 | application/json | 200        |
      | 4    | customer    | DELETE         | /deleteCustomer/107956 | JSON          | Mozilla/5.0 | application/json | 200        |
