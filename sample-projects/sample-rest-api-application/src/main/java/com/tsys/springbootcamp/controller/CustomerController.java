package com.tsys.springbootcamp.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.trace.http.HttpTrace.Response;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.tsys.springbootcamp.entity.Customer;
import com.tsys.springbootcamp.entity.ResponseMessage;
import com.tsys.springbootcamp.service.CustomerService;

@RestController
@RequestMapping("/customer")
public class CustomerController {
	
	@Autowired
	CustomerService customerService;
	
	@RequestMapping(path="/createCustomer",method=RequestMethod.POST,consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
	public Customer createCustomer(@RequestBody Customer customer){
		
		Customer cust=customerService.createCustomer(customer);
		return cust;
	}
	
	@RequestMapping(path="/updateCustomer/{customerCode}", method=RequestMethod.PUT,consumes={"application/json",MediaType.APPLICATION_JSON_VALUE},produces={MediaType.APPLICATION_JSON_VALUE})
	public Optional<Customer> updateCustomer(@PathVariable("customerCode") Integer customerCode,@RequestBody Customer customer){
		
		Optional<Customer> cust=customerService.updateCustomer(customer, customerCode);
		return cust;
	}
	
	@RequestMapping(path="/deleteCustomer/{customerCode}",method=RequestMethod.DELETE,consumes={"application/json",MediaType.APPLICATION_JSON_VALUE},produces={MediaType.APPLICATION_JSON_VALUE})
	public ResponseMessage deleteCustomer(@PathVariable("customerCode") Integer customerCode){
		ResponseMessage responseMessage=new ResponseMessage();

		Boolean result=customerService.deleteCustomer(customerCode);
		
		if(result==true){
			responseMessage.setResponseCode("0000");
			responseMessage.setResponseMessage("Customer Deleted");
			responseMessage.setCustomerCode(customerCode);
			responseMessage.setStatus("PASS");
		}else{
			responseMessage.setResponseCode("E403");
			responseMessage.setResponseMessage("Customer Not Found");
			responseMessage.setCustomerCode(customerCode);
			responseMessage.setStatus("FAIL");
		}
		
		return responseMessage;
	}
	
	@RequestMapping(path="/getCustomerDetails/{customerCode}",method=RequestMethod.GET,consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
	public Optional<Customer> getCustomerDetailsWithCustomerCode(@PathVariable("customerCode") Integer customerCode){
		
		Optional<Customer> cust=customerService.getCustomerDetailsByCustomerCode(customerCode);
		return cust;
	}
	
	@GetMapping(path = "/getAllCustomerList", produces={MediaType.APPLICATION_XML_VALUE,MediaType.APPLICATION_JSON_VALUE})
    public List<Customer> getAllCustomerList() {
        return customerService.getAllCustomerList();
    }
	
	@RequestMapping(path = "/getCustomerDetails/{customerCode}",method=RequestMethod.HEAD)
    public String getAllCustomerListHead() {
		return "Head";       
    }
	

	@RequestMapping(path="/updateCustomer/{customerCode}", method=RequestMethod.PATCH,consumes={"application/json",MediaType.APPLICATION_JSON_VALUE},produces={MediaType.APPLICATION_JSON_VALUE})
	public Optional<Customer> updateCustomerSpecificFields(@PathVariable("customerCode") Integer customerCode,@RequestBody Customer customer){
		
		Optional<Customer> cust=customerService.updateCustomer(customer, customerCode);
		return cust;
	}
	
	@RequestMapping(path="/getCustomerSupportedOperations", method=RequestMethod.OPTIONS)
	public String getSupportedOperations(){		
		return "<operations>GET, PUT, POST, DELETE, PATCH, OPTIONS, HEAD, TRACE</operations>";
	}  
	

}
