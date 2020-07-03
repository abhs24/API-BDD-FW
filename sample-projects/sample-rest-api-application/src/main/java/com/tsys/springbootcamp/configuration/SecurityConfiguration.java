package com.tsys.springbootcamp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@EnableWebSecurity
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {
	@Override
	protected void configure(HttpSecurity http) throws Exception {

		
		  http.csrf().disable().authorizeRequests()
		  .antMatchers("/customer/getCustomerDetails/**").permitAll()
		  .antMatchers("/customer/getAllCustomerList").permitAll()
		  .antMatchers("/customer/createCustomer").permitAll()
		  .antMatchers("/customer/deleteCustomer/**").permitAll()
		  .antMatchers("/customer/updateCustomer/**").permitAll()
		  .antMatchers("/customer/getCustomerSupportedOperations/**").permitAll()
		  //.antMatchers("/customer/deleteCustomer/**").hasRole("ADMIN")
		  //.antMatchers("/customer/updateCustomer/**").hasRole("SUPERVISOR")
		  .anyRequest().authenticated().and().httpBasic().and()
		  .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
		 

	}

	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.inMemoryAuthentication().withUser("ADMIN").password(encoder().encode("Password123")).roles("ADMIN");
		auth.inMemoryAuthentication().withUser("SUPERVISOR").password(encoder().encode("Password123"))
				.roles("SUPERVISOR");
	}

	@Bean
	public PasswordEncoder encoder() {
		return new BCryptPasswordEncoder();
	}
}
