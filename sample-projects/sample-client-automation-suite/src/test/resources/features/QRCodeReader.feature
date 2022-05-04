Feature: Read QR Code
    
    @ReadQRCode
  Scenario: Read the QR Code and parse it to JSON
    Given Test Case id is "TC_ID_1"
    #------------------------------------------------------------------------------------------------------------------------
   	When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    And the user sends the "POST" request to base URI
    # Let's assume that responses of above api is QR code as a image
    Then Decode QR code from path "qrcode.jpg" and verifies value of node "scheme" as "Amex"
 