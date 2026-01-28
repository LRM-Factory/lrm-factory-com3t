package com.senolys.com3t;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Import;

import com.senolys.com3t.configuration.ElasticClientConfig;
import com.senolys.com3t.configuration.SpringConfigurationConfig;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class})
@Import({SpringConfigurationConfig.class,ElasticClientConfig.class})
public class Com3tApplication {

	public static void main(String[] args) {
		SpringApplication.run(Com3tApplication.class, args);
	}

}
