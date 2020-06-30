package com.tsys.springbootcamp.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.tsys.springbootcamp.entity.Customer;

@Repository
public interface CustomerRepository extends CrudRepository<Customer, Integer> {
	
	Optional<Customer> findById(Integer customerCode);
	
	List<Customer> findAll();
	
/*	@Query("SELECT CUSTOMERCODE FROM CUSTOMER")
    public List<String> getAllCustomerList();*/
	

}
