Feature: Client Specific Feature

  @Test
  Scenario Outline: To verify is user is test xml changes
    # Given Test Case id is "TC_ID_1"
    # ************* This step can be used if we want to use Qtest Integration ************************
    Given user execute testcase Id "TC-16" and module 'TestCases->Subject->CMF->2019 Test Cases->19.6.1 test cases->Defects'
    # XML
    When the user gets "XML" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sets the request header parameter "testing" as "testing"
    # Run time Test Data Generation Steps
    And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "randomNumber" at test case level
    And the user generates "<<<SYSDATE>>>" and save in property "todaysSystemDate" at test case level
    And the user generates "<<<SYSDATE+1>>>" and save in property "tomorrowsSystemDate" at test case level
    And the user generates "<<<SYSDATE-2>>>" and save in property "yesterdaysSystemDate" at test case level
    And the user generates "<<<SYSDATE_MM-dd-yy>>>" and save in property "systemDateFormat" at test case level
    And the user generates "<<<SYSDATE_yyyy-MM-dd>>>" and save in property "systemDateFormat2" at test case level
    And the user generates "<<<REGEX_[a-zA-z0-9]{5}>>>" and save in property "sampleRegex" at test case level
    # Pre Process - Keywords usage demonstration  steps
    And the user creates preceding-sibling with name 'preNode' to request node having path "//Auth/transactionAmount"
    And the user sets the value of request node "//Auth/preNode" as "randomNumber"
    And the user creates following-sibling with name "postNode" to request node having path "xpath.xml.key"
    And the user sets the value of request node '//Auth/postNode' as 'sampleRegex'
    And the user creates child with name "childNode" to request node having path "//Auth/externalReferenceID"
    And the user sets the value of request node "//Auth/externalReferenceID/childNode" as "<<<REGEX_[a-zA-z0-9]{5}>>>"
    And the user add mutiple child nodes "sample.xml.child" to request node having path "//Auth/externalReferenceID"
    And the user verifies the presence of request node having path "//Auth/preNode"
    # Post Process
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "//Auth/externalReferenceID/childNode" matches regex "[a-zA-z0-9]{5}"
    And the user verifies response value of node "//Auth/preNode" as "randomNumber"
    When the user stores response node "//Auth/developerID" value in property "myDeveloperId"
    Then the user verifies response value of node "//Auth/developerID" as "myDeveloperId"
    And the user verifies response value of node "//Auth/developerID" as "<<<CONTAINS_00>>>"
    And the user verifies the presence of response node having path "//Auth/externalReferenceID/childNode"

    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat | transactionAmount | cardNumber       | cardType | contentType                  |
      |    1 | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML           |              1111 | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |

  @TestJson
  Scenario Outline: To verify is user is test json changes
    #Given Test Case id is "TC_ID_2"
    # This step can be used if we want to use Qtest Integration
    Given user execute testcase Id "TC-15" and module 'TestCases->Subject->CMF->2019 Test Cases->19.6.1 test cases->Defects'
    # JSON
    When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    # Run time Test Data Generation Steps
    And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "randomNumber" at test case level
    And the user generates "<<<SYSDATE>>>" and save in property "todaysSystemDate" at test case level
    And the user generates "<<<SYSDATE+1>>>" and save in property "tomorrowsSystemDate" at test case level
    And the user generates "<<<SYSDATE-1>>>" and save in property "yesterdaysSystemDate" at test case level
    And the user generates "<<<REGEX_[a-zA-z0-9]{5}>>>" and save in property "sampleRegex" at test case level
    And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "globalUserID" at test suite level
    And the user generates "<<<RANDOM_NUMBER_10>>>" and save in property "globalPassword" at test suite level
    # Pre Process - Keywords usage demonstration  steps
    And the user creates preceding-sibling with name 'preNode' to request node having path "xpath.key.test"
    And the user sets the value of request node "$.Auth.transDiscountDetails.preNode" as "ExtRef12<<<RANDOM_NUMBER_4>>>"
    And the user creates following-sibling with name "postNode" to request node having path "xpath.key.test"
    And the user sets the value of request node '$.Auth.transDiscountDetails.postNode' as 'sampleRegex'
    And the user creates child with name "child" to request node having path "$.Auth.transDiscountDetails.transDiscount"
    And the user sets the value of request node "$.Auth.transDiscountDetails.child" as "<<<REGEX_[a-zA-z0-9]{5}>>>"
    And the user add mutiple child nodes "sample" to request node having path "$.Auth.transDiscountDetails.transDiscount"
    And the user sets the value of request node "$.Auth.transDiscountDetails.transDiscount.sample" as "sample.json.child"
    And the user verifies the presence of request node having path "$.Auth.transDiscountDetails.postNode"
    # Post Process - Keywords usage demonstration  steps
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "$.Auth.notifyEmailID" matches regex "[a-zA-Z0-9\-]*\@[a-zA-Z0-9]*\.[a-zA-Z]{3}"
    When the user stores response node "$.Auth.notifyEmailID" value in property "myEmailID"
    And the user sets the value of request node '$.Auth.transDiscountDetails' as 'myEmailID'
    And the user sets the value of request node '$.Auth.notifyEmailID' as "abc@tsys.com"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "$.Auth.notifyEmailID" as "abc@tsys.com"
    And the user verifies response value of node "$.Auth.notifyEmailID" as "<<<CONTAINS_@tsys.com>>>"
    And the user verifies the presence of response node having path "$.Auth.transDiscountDetails"
		
    #************Client Specific Steps added************************************************
    #And the user adds client specific step definitions
    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      |    1 | customer    | JSON          | Mozilla/5.0 | application/json |        200 |

  @High @REST_API_POST_GET
  Scenario Outline: To verify if the is able to send POST request and then send GET request with parameter from POST response
    Given Test Case id is "TC_ID_1<SrNo>"
    #And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    And the user generates "<<<RANDOM_NUMBER_4>>>" and save in property "myRandomNumber" at test case level
    And the user sets the value of request node '$.Auth.transDiscountDetails' as 'myRandomNumber'
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "$.Auth.notifyEmailID" matches regex "[a-zA-Z0-9\-]*\@[a-zA-Z0-9]*\.[a-zA-Z]{3}"
    And the user verifies response value of node "xpath.key" as "myRandomNumber"
    When the user stores response node "$.Auth.notifyEmailID" value in property "myEmailID"
    And the user sets the value of request node '$.Auth.transDiscountDetails' as 'myEmailID'
    And the user sets the value of request node '$.Auth.notifyEmailID' as "abc@tsys.com"
    And the user sends the "POST" request to base URI
    Then the user verifies response value of node "$.Auth.notifyEmailID" as "abc@tsys.com"

    #Then the user verifies status code as "200"
    #------------------------------------------------------------------------------------------------------------------------
    #When the user sets the request header parameter "content-type" as "<contentType>"
    #And the user sends the "DELETE" request to endpoint URI "/deleteCustomer/<<<myRandomNumber>>>"
    #Then the user verifies status code as "<statusCode>"
    #
    #------------------------------------------------------------------------------------------------------------------------
    #When the user sets the request header parameter "content-type" as "<contentType>"
    #And the user sends the "GET" request to endpoint URI "/getCustomerDetails/<<<myRandomNumber>>>"
    #Then the user verifies status code as "<statusCode>"
    #And the user verifies response value of node "//customerCode" as "RES_customerCode"
    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      |    1 | customer    | JSON          | Mozilla/5.0 | application/json |        200 |

  @REST_API_POST_GET
  Scenario Outline: Testing
    Given Test Case id is "TC_ID_2<SrNo>"
    #And the user is verifying "<serviceName>" service
    #------------------------------------------------------------------------------------------------------------------------
    When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    And the user sends the "POST" request to base URI
    And the user stores response node "$.Auth.notifyEmailID" value in property "myEmailID"
    And the user sets the value of request node '$.Auth.transDiscountDetails' as 'myEmailID'

    #Then the user verifies status code as "200"
    #------------------------------------------------------------------------------------------------------------------------
    #When the user sets the request header parameter "content-type" as "<contentType>"
    #And the user sends the "DELETE" request to endpoint URI "/deleteCustomer/<<<myEmailID>>>"
    #Then the user verifies status code as "<statusCode>"
    #
    #------------------------------------------------------------------------------------------------------------------------
    #When the user sets the request header parameter "content-type" as "<contentType>"
    #And the user sends the "GET" request to endpoint URI "/getCustomerDetails/<<<myEmailID>>>"
    #Then the user verifies status code as "<statusCode>"
    #And the user verifies response value of node "//customerCode" as "myCustomerCode"
    Examples: 
      | SrNo | serviceName | MessageFormat | userAgent   | contentType      | statusCode |
      |    1 | customer    | JSON          | Mozilla/5.0 | application/json |        200 |

  @TestXMLSample
  Scenario Outline: To verify is user is test xml changes
    Given Test Case id is "TC_ID_1"
    # XML
    When the user gets "XML" request template having name as "HongKong_88"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user creates following-sibling with name "postNode" to request node having path "//*[local-name()='BusinessNum']"
    And the user sets the value of request node "//*[local-name()='postNode']" as 'RTRTTRTRT'
    And the user creates preceding-sibling with name 'preNode' to request node having path "//*[local-name()='BusinessNum']"
    And the user sets the value of request node "//*[local-name()='preNode']" as "randomNumber"

    #	And the user creates child with name "childNode" to request node having path "//Auth/externalReferenceID"
    #	And the user sets the value of request node "//Auth/externalReferenceID/childNode" as "<<<REGEX_[a-zA-z0-9]{5}>>>"
    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat | transactionAmount | cardNumber       | cardType | contentType                  |
      |    1 | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML           |              1111 | 4111111111111111 | V        | text/xml; charset=iso-8859-1 |

  @TestEmptyPayload
  Scenario Outline: To verify if the payload is empty
    Given Test Case id is "TC_ID_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI

    Examples: 
      | SrNo | MessageFormat | contentType                  | payloadFile     |
      |   11 | JSON          | application/json             | EmptyPayload    |
      |   12 | XML           | text/xml; charset=iso-8859-1 | EmptyXMLPayload |

  @DbValidation
  Scenario Outline: Auth Message Response Transaction Amount validation in Database - <SrNo>
    Given Test Case id is "TC_ID_1"
    When the user gets "<MessageFormat>" request template having name as "AuthMandatory"
    And the user sets the value of request node "//Auth/deviceID" as "<deviceID>"
    And the user sets the value of request node "//Auth/transactionKey" as "<transactionKey>"
    And the user sets the value of request node "//Auth/cardDataSource" as "MANUAL"
    And the user sets the value of request node "//Auth/transactionAmount" as "<transactionAmount>"
    And the user sets the value of request node "//Auth/cardNumber" as "<cardNumber>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI
    And the user stores response node "//AuthResponse/transactionID" value in property "RES_transactionID_<SrNo>"
    Then the user verifies response value of node "//AuthResponse/status" as "PASS"
    #DB-Validation step
    And I verify that transactionAmount in Database as "<transactionAmount>" for "RES_transactionID_<SrNo>"

    Examples: 
      | SrNo | deviceID       | transactionKey                   | MessageFormat | transactionAmount | cardNumber       | cardType | contentType                  | ExpectedAuthBuffer                                                                                                                                                                            |
      |    1 | 11050666655501 | Z9PPBLPX5YBF2K9LH6B0KZ50X904C0D8 | XML           |               100 | 4111111111111111 | V        | text/xml; charset=iso-8859-1 | D4.99999588800000023559991515JR84084094089 007085999Y$$$$54MT4111111111111111#1220####1111###Automation Merchant - RetColumbus CA###0200006590030##%001!010%022%026A#%034%027B00101654140%061 |

  @DbResultsInMap
  Scenario: Store query result in Map data structure
    Given Test Case id is "TC_ID_1"
    #DB-Validation step
    Then I store the output of query in ListOfMaps
    Then I store the output of query in Json

  @NtlmAuthGET
  Scenario: To verify the Ntlm Authentication for GET API
    Given Test Case id is "TC_ID_Ntlm_Authentication_GET"
    When the user sets the request windows ntlm authentication
    And the user is verifying "authentication" service
    And the user sends the "GET" request to endpoint URI "/#showExample10"
    And the user sets the request header parameter "content-type" as "text/xml; charset=utf-8"
    Then the user verifies status code as "200"
      
  @NtlmAuthPOST
  Scenario: To verify the Ntlm Authentication for POST API
    Given Test Case id is "TC_ID_Ntlm_Authentication_POST"   
    When the user gets "SOAP" request template having name as "NTLMAuth"
    And the user sets the request windows ntlm authentication
    And the user sets the request header parameter "content-type" as "text/xml; charset=utf-8"
    And the user sets the request header parameter "SOAPAction" as "Valid_Soap_Action"
    And the user sends the "POST" request to base URI
    Then the user verifies status code as "200"
   
  @TestPayloadWithEmptyBody
  Scenario Outline: To verify if the payload is empty
    Given Test Case id is "TC_ID_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sends the "POST" request to base URI

    Examples: 
      | SrNo | MessageFormat | contentType                  | payloadFile     |
      |   11 | JSON          | application/json             |   	null				|
      
  @UploadAttachmentToQTest
  Scenario: To verify if user is able to upload attachment to QTest from given path
    # ************* This step can be used if we want to use Qtest Integration and upload attachment ************************
    Given user execute testcase Id "TC-16" and module 'TestCases->Subject->CMF->2019 Test Cases->19.6.1 test cases->Defects' and sets attachment path as 'D://Login.html'
   
  
   @QueryParams
  Scenario Outline: Add query parameters to the Base URI
    Given Test Case id is "TC_ID_<SrNo>"
    When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sets the request query parameter "fname" as "Peter Thomas"  
    And the user sets the request query parameter "email" as "pthomas@abc.com"  
    And the user sets the request query parameter "endDate" as "2022-05-16 21:00:00.000000"
    And the user sends the "GET" request to base URI
    Then the user verifies status code as "418"
		
    Examples: 
      | SrNo | MessageFormat | contentType   							 			| payloadFile |
      |   11 | JSON          | application/json;charset=utf-8 	| null        |
      
  @QueryParams
  Scenario Outline: Add query parameters to the Endpoint URI through DataTable
    Given Test Case id is "TC_ID_<SrNo>"
    And the user is verifying "<serviceName>" service
    When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
    And the user sets the request header parameter "content-type" as "<contentType>"
    And the user sets the request query parameters from datatable
      | key  				| value        											|
      | fname			  | Peter Thomas  								    |
      | endDate 		| 2022-05-16 21:00:00.000000				|
      |	email				|	pthomas@abc.com										|
    And the user sends the "GET" request to endpoint URI "/pet"
    Then the user verifies status code as "200"
		
    Examples: 
      | SrNo |serviceName | MessageFormat | contentType   									| payloadFile |
      |   11 | api				|	JSON          | application/json;charset=utf-8 	| null        |   
      
   @FileUpload
  Scenario Outline: Upload file as body parameter in POST request
    Given Test Case id is "TC_ID_<SrNo>"
    And the user is verifying "<serviceName>" service
    When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
    And the user sets the request header parameter "Authorization" as "system XYZ"
    And the user sets the request body parameter "multipartDoc" as file upload path "/src/test/resources/images/sample.jpeg"
    And the user sends the "POST" request to endpoint URI "/v1/upload-doc/upload"
    #And the user sends the "POST" request to base URI
    Then the user verifies status code as "200"
			
		Examples: 
      | SrNo |serviceName | MessageFormat | contentType   									| payloadFile |
      |   11 | api				|	JSON          | application/json;charset=utf-8 	| null        |     
      
		@UploadFormDataParameter
  Scenario: Send text format form data as request body parameter.
    Given Test Case id is "TC_ID_<SrNo>"
    When the user sets the request header parameter "Authorization" as "system XYZ"
    And the user sets the request body parameter "FormDataParameterKey" as type text "FormDataParameterValue"
    And the user sends the "POST" request to endpoint URI "/v1/upload-doc/upload"
    #And the user sends the "POST" request to base URI
    Then the user verifies status code as "200"  
    
    @XWwwFormUrlEncodedParams
  Scenario: Send 'x-www-form-UrlEncoded' as request body parameter.
    Given Test Case id is "TC_ID_<SrNo>"
    When the user sets the request body parameter as xxx-www-form-url-encoded "UrlEncodedParameterKey" as "UrlEncodedParameterValue"
    And the user sends the "POST" request to endpoint URI "/v1/upload-doc/upload"
    #And the user sends the "POST" request to base URI
    Then the user verifies status code as "200"  
    
  @RallyIntegration
  Scenario: Verify the Rally Integration Functionality
  	# ************* This step can be used if we want to use Rally Integration ************************
    Given user execute testcase Id "TC323180" and testSet 'TS999' in rally
    When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    # Post Process
    And the user sends the "POST" request to base URI
    Then the user verifies status code as "200"  
    
  @TestRetryJson
  Scenario Outline: Verify Re-try Functionality based on Node Value for end point URI (https://reqres.in/api/users/2)
  Given Test Case id is "TC_ID_<ID>"
  And the user sets the request header parameter "content-type" as "application/json"
  And the user sends the "<Method>" request to endpoint URI "/api/users/2"
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to endpoint URI "/api/unknown/2" with retry count "<RetryCount>" and wait "<WaitTime>" seconds until response value of node "data.name" as "Surendra Kumar"
    
   Examples:
    | ID | ServiceName    | Method 	|  StatusCode | SuccessMsgNode   	| SuccessMsg | RetryCount | WaitTime |
    |  1 | image-matcher | GET   		|       200  	| data.id 					|    2 			 | 5 					| 5 				|
      
      
  @TestRetryJson
 	Scenario Outline: Verify Re-try Functionality based on Status Code for end point URI (https://reqres.in/api/users/2)
  Given Test Case id is "TC_ID_<ID>"
  And the user sets the request header parameter "content-type" as "application/json"
  And the user sends the "<Method>" request to endpoint URI "/api/unknown/2"
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to endpoint URI "/api/unknown/2" with retry count "<RetryCount>" and wait "<WaitTime>" seconds until status code as "<ExpectedStatusCode>"

	Examples:
   | ID | Method |   StatusCode | SuccessMsgNode   	| SuccessMsg 	| RetryCount 	| WaitTime | ExpectedStatusCode |
   |  1 | GET   |       200 		| data.id 					|    2 				| 5 					| 2 				| 401 							|
      
  @TestRetryXML
  Scenario Outline: Verify Re-try Functionality based on Node Value for end point URI (https://www.w3schools.com/xml/simple.xml) 
  Given Test Case id is "TC_ID_<ID>"
  And the user sets the request header parameter "content-type" as "text/xml"
  And the user sends the "<Method>" request to endpoint URI "/xml/simple.xml"
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to endpoint URI "/xml/simple.xml" with retry count "<RetryCount>" and wait "<WaitTime>" seconds until response value of node "//*[text()='French Toast1']" as "French Toast"
       
	Examples:
   | ID | Method 	|   StatusCode 		| SuccessMsgNode   									| SuccessMsg 					| RetryCount 	| WaitTime | 
   |  1 | GET   	|       200 			| //*[text()='French Toast'] 				|    French Toast			| 5 					| 2 				|    
   
  @TestRetryXML
  Scenario Outline: Verify Re-try Functionality based on Status Code for end point URI (https://www.w3schools.com/xml/simple.xml)
  Given Test Case id is "TC_ID_<ID>"
  And the user sets the request header parameter "content-type" as "text/xml"
  And the user sends the "<Method>" request to endpoint URI "/xml/simple.xml"
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to endpoint URI "/xml/simple.xml" with retry count "<RetryCount>" and wait "<WaitTime>" seconds until status code as "<ExpectedStatusCode>"
       
	Examples:
   | ID | Method 	|   StatusCode 		| SuccessMsgNode   									| SuccessMsg 					| RetryCount 	| WaitTime | ExpectedStatusCode |
   |  1 | GET   	|       200 			| //*[text()='French Toast'] 				|    French Toast			| 5 					| 2 				| 400							|
      
      
  @TestRetryJson
 	Scenario Outline: Verify Re-try Functionality based on Status Code for base URI (https://reqres.in/api/users/2)
  Given Test Case id is "TC_ID_<ID>"
  When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
  And the user sets the request header parameter "content-type" as "application/json;charset=utf-8"
  And the user sends the "<Method>" request to base URI
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to base URI with retry count "<RetryCount>" and wait "<WaitTime>" seconds until status code as "<ExpectedStatusCode>"
  
  	Examples:
   | ID 	| Method 	|   StatusCode 	| SuccessMsgNode   	| SuccessMsg 	| RetryCount 	| WaitTime | ExpectedStatusCode | payloadFile | MessageFormat |
   |  1	 | GET   	|       200 		| data.id 						|    2 				| 5 					| 2 				| 404 							| null				|JSON         	|
   
   
  @TestRetryJson
  Scenario Outline: Verify Re-try Functionality based on Node Value for base URI (https://reqres.in/api/users/2)
  Given Test Case id is "TC_ID_<ID>"
  When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
  And the user sets the request header parameter "content-type" as "application/json;charset=utf-8"
  And the user sends the "<Method>" request to base URI
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to base URI with retry count "<RetryCount>" and wait "<WaitTime>" seconds until response value of node "data.first_name" as "Manu"
  
  Examples:
    | ID | Method 	|  StatusCode | SuccessMsgNode   	| SuccessMsg | RetryCount | WaitTime 	| payloadFile 		| MessageFormat |
    |  1 | GET   		|       200  	| data.id 					|    2 			 | 5 					| 2 				|null					|JSON         	|
    
  @TestRetryXML
  Scenario Outline:Verify Re-try Functionality based on Node Value for base URI (https://www.w3schools.com/xml/simple.xml)
  Given Test Case id is "TC_ID_<ID>"
  When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
  And the user sets the request header parameter "content-type" as "text/xml; charset=iso-8859-1"
  And the user sends the "<Method>" request to base URI
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to base URI with retry count "<RetryCount>" and wait "<WaitTime>" seconds until response value of node "//*[text()='French Toast']" as "French Toast1"
       
	Examples:
   | ID | Method 	|   StatusCode 		| SuccessMsgNode   									| SuccessMsg 					| RetryCount 	| WaitTime 	|  payloadFile 		| MessageFormat |
   |  1 | GET   	|       200 			| //*[text()='French Toast'] 			|    French Toast			| 5 					| 2 				| null						|XML         	|
      
      
  @TestRetryXML
  Scenario Outline: Verify Re-try Functionality based on Status Code for base URI (https://www.w3schools.com/xml/simple.xml)
  Given Test Case id is "TC_ID_<ID>"
  When the user gets "<MessageFormat>" request template having name as "<payloadFile>"
  And the user sets the request header parameter "content-type" as "text/xml; charset=iso-8859-1"
  And the user sends the "<Method>" request to base URI
  Then the user verifies status code as "<StatusCode>"
  And the user verifies response value of node "<SuccessMsgNode>" as "<SuccessMsg>"
  And the user sends the "<Method>" request to base URI with retry count "<RetryCount>" and wait "<WaitTime>" seconds until status code as "<ExpectedStatusCode>"
       
	Examples:
   | ID | Method 	|   StatusCode 		| SuccessMsgNode   									| SuccessMsg 					| RetryCount 	| WaitTime 	|  payloadFile 		| MessageFormat |ExpectedStatusCode |
   |  1_1 | GET   	|       200 			| //*[text()='French Toast'] 			|    French Toast			| 5 					| 2 				| null						|XML         		| 400									|
   

        