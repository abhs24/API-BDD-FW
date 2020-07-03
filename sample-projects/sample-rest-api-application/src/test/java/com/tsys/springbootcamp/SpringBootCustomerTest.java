package com.tsys.springbootcamp;


import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import com.tsys.springbootcamp.entity.Customer;
import com.tsys.springbootcamp.repository.CustomerRepository;
import com.tsys.springbootcamp.service.CustomerService;


@org.springframework.boot.test.context.SpringBootTest
public class SpringBootCustomerTest {

	    @InjectMocks
	    CustomerService customerService;
	    
	    @Mock
	    CustomerRepository customerRepository;
	    
	    @Test
	    public void createCustomerTest() {
	        
	    	System.out.println("********* createCustomerTest ********");
	    	Customer customer = new Customer();
	        customer.setCustomerCode(123456);
	        customer.setFirstName("TestFirstName");
	        customer.setLastName("TestLastName");
	        customer.setCustomerStatus("ACTIVE");
	       
	        Mockito.when(customerRepository.save(Mockito.any())).thenReturn(customer);     
	               
	        Customer cust = customerService.createCustomer(customer);
	        assertEquals(cust.getCustomerCode(),customer.getCustomerCode());
	    }
	    
	    
	}
