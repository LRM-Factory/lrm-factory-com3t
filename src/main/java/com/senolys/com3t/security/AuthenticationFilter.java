package com.senolys.com3t.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.GenericFilterBean;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
@Order(1)
public class AuthenticationFilter extends GenericFilterBean {
	
	private static final String AUTH_TOKEN_HEADER_NAME = "COM3T-API-KEY";
	@Value("${com3t.security.auth-api-value}")
	private String authApiValue;
	
	@Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain)
      throws IOException, ServletException {

    	String apiKey = ((HttpServletRequest)request).getHeader(AUTH_TOKEN_HEADER_NAME);
    	String urlRequest = ((HttpServletRequest) request).getRequestURI(); // To intercep specific URLS

        if ( urlRequest.startsWith("/built") || urlRequest.startsWith("/js") || urlRequest.startsWith("/actuator") ||
				urlRequest.startsWith("/rules") || urlRequest.startsWith("/v3/api-docs") ||
				urlRequest.startsWith("/swagger-ui/") || urlRequest.startsWith("/public") ||
				urlRequest.startsWith("/css") || (apiKey != null && apiKey.equals(authApiValue))) {
			Authentication authentication = new ApiKeyAuthentication(apiKey, AuthorityUtils.NO_AUTHORITIES);
			SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        }else {
        	response.resetBuffer();
        	response.setContentType("application/json");
        	response.getOutputStream().print("{\"error\":\"Invalid API Key\"}");
        	response.flushBuffer();
        }

    }
}
