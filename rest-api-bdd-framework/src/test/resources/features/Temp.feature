Feature: REST API Template

  #*************************************************************************************************************************************
  @REST_API_POST_DELETE
  Scenario Outline: To verify if the is able to send POST request and then send DELETE request with parameter from POST response
    Given Test Case id is "TC_ID_1<SrNo>"
    And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "sample1"
    And the user sets the value of request node "//merchantname" as "XXXXXXXXXXXXXXXXXXx"
 

    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      | 1    | customer    | JSON          | Mozilla/5.0 | application/json | 200        |

  #*************************************************************************************************************************************
 