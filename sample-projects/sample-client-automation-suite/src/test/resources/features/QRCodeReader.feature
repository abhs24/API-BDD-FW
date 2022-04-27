Feature: Read QR Code
 
  @ReadQRCode
  Scenario: Read the QR Code and parse it to JSON
    Given Test Case id is "TC_ID_1"
    #QR-Code Read Steps
    Then Read QR code from  path "qrcode.jpg" and return data in JSON Format
    