Feature: TransIT API Automation

  #***********************************************************************************************************************************************************************
  @TransIT_TEST
  Scenario Outline: To verify is user is able to submit TransIT POST request successfully
    Given Test Case id is "TC_ID_1<SrNo>"
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "<MessageFormat>" request template having name as "AuthWithMandatoryData"
    And the user sets the value of request node "//deviceID" as "<Ex_deviceID>"
    And the user sets the value of request node "//transactionKey" as "<Ex_transactionKey>"
    And the user sets the value of request node "//transactionAmount" as "<Ex_transactionAmount>"
    And the user sets the request header parameter "content-type" as "<Ex_contentType>"
    And the user sends the "POST" request to base URI
    And the user stores response node "//transactionID" value in property "DS-res_transactionID"
    Then the user verifies response value of node "//status" as "PASS"

    Examples: 
      | SrNo | Ex_deviceID    | Ex_transactionKey                | MessageFormat | Ex_transactionAmount | Ex_contentType               |
      | 1    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON          | 1111                 | text/xml; charset=iso-8859-1 |
      | 2    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML           | 2222                 | text/xml; charset=iso-8859-1 |
      | 3    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON          | 3333                 | text/xml; charset=iso-8859-1 |
      | 4    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML           | 4444                 | text/xml; charset=iso-8859-1 |
      | 5    | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | JSON          | 5555                 | text/xml; charset=iso-8859-1 |