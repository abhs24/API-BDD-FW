Feature: Read QR Code
    
    @ReadQRCodeImage
 Scenario: Read the QR Code and parse it to JSON
    Given Test Case id is "TC_ID_1"
    #------------------------------------------------------------------------------------------------------------------------
   	When the user gets "JSON" request template having name as "TestCaseTemplate"
    And the user sets the request header parameter "content-type" as "application/json"
    And the user sends the "POST" request to base URI
    # Let's assume that responses of above api is QR code as a image
    Then Decode QR code from path "qrcode.jpg" and verifies value of node "scheme" as "Amex" 
    
    @DownloadandReadQRCodeImage
       Scenario Outline:  Verify that response code for successfully fetching the Barcode.
                                        
         Given Test Case id is "TC_ID_<ID>"
         And   the user is verifying "<ServiceName>" service
         When  the user gets "JSON" request template having name as "BarcodeManagerController"
         And   the user sets the request header parameter "Authorization" as "AuthToken"
         And   the user sets the request header parameter "X-GP-Version" as "2019-09-30"
         And   the user sets the request header parameter "content-type" as "application/json"
         When  the user sends the "<Method>" request to endpoint URI "<EndPoint>" which download image "demo.png"
         Then  the user verifies status code as "<StatusCode>"
         Then  Decode QR code from path "demo.png" and verifies value of node "scheme" as "Abc"
         
         Examples:
                |    ID|ServiceName         | Method | StatusCode| EndPoint                                             |Path                                                             |
                | 1    |barcode-manager     | POST   | 200       | /api/v1/barcodemanager/barcode/file |BarcodeRequest/BarcodeManagerController|

