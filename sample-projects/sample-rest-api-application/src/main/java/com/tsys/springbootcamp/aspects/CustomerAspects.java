package com.tsys.springbootcamp.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class CustomerAspects {
	
	   @Before(value = "execution(* com.tsys.springbootcamp.service.CustomerService.*(..)) ")
	    public void beforeAdvice(JoinPoint joinPoint) {
	        System.out.println("Before method:" + joinPoint.getSignature());
	       // System.out.println("Before method Args:" + joinPoint.getArgs()[0]);
	        
	    }

	   @After(value = "within(com.tsys.springbootcamp..*)")
	    public void afterAdvice(JoinPoint joinPoint) {
	        System.out.println("After method:" + joinPoint.getSignature());
	    }

}
