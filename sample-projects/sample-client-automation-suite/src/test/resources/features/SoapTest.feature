Feature: Calculator Web Service Automation

  @Addition
  Scenario Outline: To verify user is able to add 2 values successfully
    Given Test Case id is "TC_ID_001_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "SoapAdd"
    And the user sets the value of request node "//*[local-name()='number1']" as "<number1>"
    And the user sets the value of request node "//*[local-name()='number2']" as "<number2>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//*[local-name()='result']" as "<result>"

    Examples: 
      | SrNo | MessageFormat | contentType                  | number1 | number2 | result |
      |    1 | SOAP          | text/xml; charset=iso-8859-1 |     111 |     222 |    333 |
      |    2 | SOAP          | text/xml; charset=iso-8859-1 |     222 |     333 |    555 |
      |    3 | SOAP          | text/xml; charset=iso-8859-1 |   12345 |       5 |  12350 |

  #***********************************************************************************************
  @Addition
  Scenario Outline: To verify user is able to add 2 values successfully
    Given Test Case id is "TC_ID_001_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "SoapAdd"
    And the user sets the value of request node "//*[local-name()='number1']" as "<number1>"
    And the user sets the value of request node "//*[local-name()='number2']" as "<number2>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//*[local-name()='result']" as "<result>"

    Examples: 
      | SrNo | MessageFormat | contentType                  | number1 | number2 | result |
      |    1 | SOAP          | text/xml; charset=iso-8859-1 |     111 |     222 |      0 |

  #*****************************************************************************************
  @Division-Fault
  Scenario Outline: To verify user is getting error when dividing by 0
    Given Test Case id is "TC_ID_002_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "SoapDiv"
    And the user sets the value of request node "//*[local-name()='number1']" as "111"
    And the user sets the value of request node "//*[local-name()='number2']" as "0"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//*[local-name()='faultcode']" as "SOAP-ENV:Server"
    And the user verifies response value of node "//*[local-name()='faultstring']" as "<FaultErrorMessage>"

    Examples: 
      | SrNo | MessageFormat | contentType                  | FaultErrorMessage     |
      |    1 | SOAP          | text/xml; charset=iso-8859-1 | Divisor can't be null |
  #*********************************************************************************************
