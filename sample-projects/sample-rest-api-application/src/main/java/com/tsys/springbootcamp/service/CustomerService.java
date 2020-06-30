package com.tsys.springbootcamp.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tsys.springbootcamp.entity.Customer;
import com.tsys.springbootcamp.exception.CustomerIdNotfoundException;
import com.tsys.springbootcamp.repository.CustomerRepository;


@Service
public class CustomerService {
	
	@Autowired
	CustomerRepository customerRepository;
	
	public Customer createCustomer(Customer customer){
		
		Customer cust=customerRepository.save(customer);
		cust.setCustomerId(customer.getCustomerId());
		cust.setCustomerCode(customer.getCustomerCode());
		cust.setFirstName(customer.getFirstName());
		cust.setMiddleName(customer.getMiddleName());
		cust.setLastName(customer.getLastName());
		cust.setSsn(customer.getSsn());
		cust.setGender(customer.getGender());
		cust.setOccupation(customer.getOccupation());
		cust.setCustomerStatus(customer.getCustomerStatus());
		return customer;	
	}
	
	//Secure
	public Optional<Customer> updateCustomer(Customer customer,Integer customerCode){
		Optional<Customer> customerToBeUpdated=customerRepository.findById(customerCode);
		
		if(!customerToBeUpdated.isPresent())
			throw new CustomerIdNotfoundException();
		
		customerToBeUpdated.get().setCustomerCode(customer.getCustomerCode());
		customerToBeUpdated.get().setCustomerId(customer.getCustomerId());
		customerToBeUpdated.get().setFirstName(customer.getFirstName());
		customerToBeUpdated.get().setLastName(customer.getLastName());
		customerToBeUpdated.get().setGender(customer.getGender());
		customerToBeUpdated.get().setMiddleName(customer.getMiddleName());
		customerToBeUpdated.get().setOccupation(customer.getOccupation());
		customerToBeUpdated.get().setSsn(customer.getSsn());
		return customerToBeUpdated;

	}
	
	public boolean deleteCustomer(Integer customerCode){
		
		Boolean flag=false;
		Optional<Customer> custList=customerRepository.findById(customerCode);		
		if(!custList.isPresent())
			return flag;
			//throw new CustomerIdNotfoundException();
		
		customerRepository.deleteById(customerCode);
		flag=true;
		
		return flag;
	}
	
	//NonSecure
	public List<Customer> getAllCustomerList() {
        return (List<Customer>)customerRepository.findAll();

    }
	
	public Optional<Customer> getCustomerDetailsByCustomerCode(Integer customerCode ){	
		Optional<Customer> custList=customerRepository.findById(customerCode);
		if(!custList.isPresent())
			throw new CustomerIdNotfoundException();
		return custList;
	}
	
}
