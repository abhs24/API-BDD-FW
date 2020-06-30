package com.tsys.springbootcamp.entity;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

public class ResponseMessage {
	
	
	private String responseMessage;
	private String responseCode;
	private String status;
	private Integer customerCode;
	private Customer customer;
	
	public Integer getCustomerCode() {
		return customerCode;
	}
	
	public void setCustomerCode(Integer customerCode) {
		this.customerCode = customerCode;
	}
	
	public String getResponseMessage() {
		return responseMessage;
	}
	
	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}
	
	public String getResponseCode() {
		return responseCode;
	}
		
	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}
		
	public String getStatus() {
		return status;
	}
	
	public void setStatus(String status) {
		this.status = status;
	}
	
}
