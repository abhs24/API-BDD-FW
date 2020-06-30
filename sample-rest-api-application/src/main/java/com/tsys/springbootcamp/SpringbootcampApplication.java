package com.tsys.springbootcamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication
//@EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
public class SpringbootcampApplication {

	private static final Logger log = LoggerFactory.getLogger(SpringbootcampApplication.class);

	public static void main(String[] args) {
		log.info("--------------------------------------");
		log.info("STARTING springbootcamp application");
		log.info("--------------------------------------");
		SpringApplication.run(SpringbootcampApplication.class, args);
		log.info("--------------------------------------");
		log.info("APPLICATION started succesfully...");
		log.info("--------------------------------------");
		log.info("--------------NEW-----------------");
	}

}
