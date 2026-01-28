package com.senolys.com3t.configuration;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.senolys.com3t.security.AuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableAsync
public class SpringConfigurationConfig{

	/**
	 * Spring config which includes Swagger description of the endpoints + disable (for now) CORS restriction
	 * @param http
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("removal")
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationFilter authenticationFilter) throws Exception {
		http.authorizeHttpRequests((authz) -> {
			authz.requestMatchers("/actuator/**","/public/**","/built/**", "/css/**", "/rules/**","/swagger-ui/**", "/v3/api-docs*").permitAll().anyRequest().authenticated();
			}).httpBasic(withDefaults());
		http.addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);
		http.cors().and().csrf().disable();
		return http.build();
	}
}
